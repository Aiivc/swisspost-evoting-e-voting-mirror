/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validateCiphertextSize;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validatePlaintextSize;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_READ_MANIFEST_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_UNZIP_FILE_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService;
import ch.post.it.evoting.securedatamanager.shared.process.CompressionService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;

@DisplayName("ImportExportService")
class ImportExportServiceTest {

	private static final char[] PASSWORD = "Password_Password_123456".toCharArray();
	private static final String ELECTION_EVENT_SEED = "NE_20231124_TT05";
	private static final int EXCHANGE_INDEX = 1;
	private static final int SALT_BYTE_LENGTH = 16;
	private static final int NONCE_BYTE_LENGTH = 12;
	private static final int GCM_TAG_BYTE_LENGTH = 16;

	private final String electionEventId = UUIDGenerator.getInstance().generate();

	private FileSystemService fileSystemService;

	@TempDir
	private Path tempDir;

	@BeforeEach
	void setUpFileSystemService() {
		fileSystemService = spy(new FileSystemService());
	}

	@Nested
	@DisplayName("importElectionEventData with")
	class ImportElectionEventDataTest {

		private final Random random = RandomFactory.createRandom();

		private CompressionService compressionService;
		private StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService;
		private ImportExportDatabaseService importExportDatabaseService;
		private ImportExportFileSystemService importExportFileSystemService;
		private ImportExportManifestService importExportManifestService;
		private ElectionEventService electionEventService;
		private ImportExportService importExportService;

		@BeforeEach
		void setUp() {
			compressionService = new CompressionService();
			symmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(random,
					Argon2Factory.createArgon2(Argon2Profile.TEST));
			importExportDatabaseService = mock(ImportExportDatabaseService.class);
			importExportFileSystemService = mock(ImportExportFileSystemService.class);
			importExportManifestService = new ImportExportManifestService(DomainJsonMapper.getNewInstance(), ELECTION_EVENT_SEED);
			electionEventService = mock(ElectionEventService.class);
			final PathResolver pathResolver = mock(PathResolver.class);

			importExportService = new ImportExportService(pathResolver, fileSystemService, compressionService, electionEventService,
					importExportDatabaseService, importExportManifestService, importExportFileSystemService, symmetricEncryptionDecryptionService,
					ELECTION_EVENT_SEED, PASSWORD);
		}

		@Test
		@DisplayName("a valid export imports the database and the file system once")
		void validExport() throws IOException {
			final Path export = writeExport(validExportBytes());

			importExportService.importElectionEventData(EXCHANGE_INDEX, export);

			verify(importExportDatabaseService).importDatabase(any());
			verify(importExportFileSystemService).importFileSystem(any());
			assertTemporaryDirectoryDeleted();
		}

		@Test
		@DisplayName("a wrong password throws UncheckedIOException with the unzip-failure message and imports nothing")
		void wrongPassword() throws IOException {
			final char[] otherPassword = "Other_Password_123456789".toCharArray();
			final Path export = writeExport(exportBytesEncryptedWith(otherPassword));

			final UncheckedIOException exception = assertThrowsExactly(UncheckedIOException.class,
					() -> importExportService.importElectionEventData(EXCHANGE_INDEX, export));

			assertEquals(CANNOT_UNZIP_FILE_MESSAGE, exception.getMessage());
			assertNoImport();
			assertTemporaryDirectoryDeleted();
		}

		@ParameterizedTest(name = "{0} throws UncheckedIOException with the unzip-failure message and imports nothing")
		@DisplayName("a tampered export throws UncheckedIOException with the unzip-failure message and imports nothing")
		@MethodSource("tamperedExports")
		void tamperedExport(final String name, final UnaryOperator<byte[]> tamper) throws IOException {
			final Path export = writeExport(tamper.apply(validExportBytes()));

			final UncheckedIOException exception = assertThrowsExactly(UncheckedIOException.class,
					() -> importExportService.importElectionEventData(EXCHANGE_INDEX, export));

			assertEquals(CANNOT_UNZIP_FILE_MESSAGE, exception.getMessage());
			assertNoImport();
			assertTemporaryDirectoryDeleted();
		}

		@Test
		@DisplayName("correctly encrypted content that is not a ZIP throws UncheckedIOException with the manifest-read-failure message and imports nothing")
		void encryptedNonZipContent() throws IOException {
			final ByteArrayOutputStream cipherBytes = new ByteArrayOutputStream();
			symmetricEncryptionDecryptionService.genStreamCiphertext(cipherBytes, new ByteArrayInputStream("this is not a zip".getBytes()), PASSWORD,
					ImmutableByteArray.EMPTY);
			final Path export = writeExport(cipherBytes.toByteArray());

			final UncheckedIOException exception = assertThrowsExactly(UncheckedIOException.class,
					() -> importExportService.importElectionEventData(EXCHANGE_INDEX, export));

			assertEquals(CANNOT_READ_MANIFEST_FILE_MESSAGE, exception.getMessage());
			assertNoImport();
			assertTemporaryDirectoryDeleted();
		}

		@Test
		@DisplayName("a file shorter than the salt and nonce throws IllegalStateException and imports nothing")
		void fileShorterThanSaltAndNonce() throws IOException {
			final Path export = writeExport(new byte[SALT_BYTE_LENGTH]);

			assertThrowsExactly(IllegalStateException.class,
					() -> importExportService.importElectionEventData(EXCHANGE_INDEX, export));

			assertNoImport();
			assertTemporaryDirectoryDeleted();
		}

		@Test
		@DisplayName("an oversized export fails before any decryption")
		void validatesCiphertextSize() throws IOException {
			final Path export = writeExport(new byte[0]);
			try (final MockedStatic<StreamableSymmetricEncryptionDecryptionService> mockedService = mockStatic(
					StreamableSymmetricEncryptionDecryptionService.class)) {
				mockedService.when(() -> validateCiphertextSize(export)).thenThrow(FailedValidationException.class);

				assertThrowsExactly(FailedValidationException.class, () -> importExportService.importElectionEventData(EXCHANGE_INDEX, export));
				mockedService.verify(() -> validateCiphertextSize(export));
			}

			verify(fileSystemService, never()).createTemporaryDirectory();
			assertNoImport();
		}

		private byte[] validExportBytes() throws IOException {
			return exportBytesEncryptedWith(PASSWORD);
		}

		private byte[] exportBytesEncryptedWith(final char[] password) throws IOException {
			final Path contentDirectory = Files.createDirectory(tempDir.resolve("export-content"));
			Files.writeString(contentDirectory.resolve("dummy.txt"), "content");
			importExportManifestService.createManifest(electionEventId, EXCHANGE_INDEX, contentDirectory);

			final ByteArrayOutputStream zipBytes = new ByteArrayOutputStream();
			compressionService.zipDirectory(zipBytes, contentDirectory);

			final ByteArrayOutputStream cipherBytes = new ByteArrayOutputStream();
			symmetricEncryptionDecryptionService.genStreamCiphertext(cipherBytes, new ByteArrayInputStream(zipBytes.toByteArray()), password,
					ImmutableByteArray.EMPTY);
			return cipherBytes.toByteArray();
		}

		private Path writeExport(final byte[] bytes) throws IOException {
			final Path export = tempDir.resolve("export.sdm");
			Files.write(export, bytes);
			return export;
		}

		private void assertNoImport() throws IOException {
			verify(importExportDatabaseService, never()).importDatabase(any());
			verify(importExportFileSystemService, never()).importFileSystem(any());
		}

		private void assertTemporaryDirectoryDeleted() {
			final ArgumentCaptor<Path> temporaryDirectory = ArgumentCaptor.forClass(Path.class);
			verify(fileSystemService).deleteDirectory(temporaryDirectory.capture());
			assertFalse(Files.exists(temporaryDirectory.getValue()));
		}

		static Stream<Arguments> tamperedExports() {
			return Stream.of(
					arguments("a flipped salt byte", (UnaryOperator<byte[]>) bytes -> flipByte(bytes, 0)),
					arguments("a flipped nonce byte", (UnaryOperator<byte[]>) bytes -> flipByte(bytes, SALT_BYTE_LENGTH)),
					arguments("a flipped first ciphertext byte",
							(UnaryOperator<byte[]>) bytes -> flipByte(bytes, SALT_BYTE_LENGTH + NONCE_BYTE_LENGTH)),
					arguments("a flipped tag byte", (UnaryOperator<byte[]>) bytes -> flipByte(bytes, bytes.length - 1)),
					arguments("a flipped central-directory byte",
							(UnaryOperator<byte[]>) bytes -> flipByte(bytes, bytes.length - GCM_TAG_BYTE_LENGTH - 30)),
					arguments("appended trailing bytes", (UnaryOperator<byte[]>) ImportExportServiceTest::appendByte),
					arguments("a stripped tag", (UnaryOperator<byte[]>) ImportExportServiceTest::stripTag));
		}
	}

	@Nested
	@DisplayName("exportElectionEventData with")
	class ExportElectionEventDataTest {

		private ImportExportFileSystemService importExportFileSystemService;
		private PathResolver pathResolver;
		private Path outputDirectory;

		@BeforeEach
		void setUp() throws IOException {
			importExportFileSystemService = mock(ImportExportFileSystemService.class);
			outputDirectory = Files.createDirectory(tempDir.resolve("output"));
			pathResolver = mock(PathResolver.class);
			when(pathResolver.resolveOutputPath()).thenReturn(outputDirectory);
		}

		@Test
		@DisplayName("an oversized export content fails before any encryption")
		void validatesPlaintextSize() throws IOException {
			final StreamableSymmetricEncryptionDecryptionService encryptionService = mock(StreamableSymmetricEncryptionDecryptionService.class);
			final ImportExportService importExportService = createImportExportService(encryptionService);
			try (final MockedStatic<StreamableSymmetricEncryptionDecryptionService> mockedService = mockStatic(
					StreamableSymmetricEncryptionDecryptionService.class)) {
				mockedService.when(() -> validatePlaintextSize(anyLong())).thenThrow(FailedValidationException.class);

				assertThrowsExactly(FailedValidationException.class, () -> importExportService.exportElectionEventData(electionEventId, EXCHANGE_INDEX));
				mockedService.verify(() -> validatePlaintextSize(anyLong()));
			}

			verify(encryptionService, never()).genStreamCiphertext(any(), any(), any(), any());
			assertEquals(0, listOutputDirectory().size());
		}

		private ImportExportService createImportExportService(final StreamableSymmetricEncryptionDecryptionService encryptionService) {
			return new ImportExportService(pathResolver, fileSystemService, new CompressionService(), mock(ElectionEventService.class),
					mock(ImportExportDatabaseService.class), new ImportExportManifestService(DomainJsonMapper.getNewInstance(), ELECTION_EVENT_SEED),
					importExportFileSystemService, encryptionService, ELECTION_EVENT_SEED, PASSWORD);
		}

		private ImmutableList<Path> listOutputDirectory() throws IOException {
			try (final Stream<Path> files = Files.list(outputDirectory)) {
				return files.collect(ImmutableList.toImmutableList());
			}
		}
	}

	private static byte[] flipByte(final byte[] bytes, final int index) {
		final byte[] tampered = bytes.clone();
		tampered[index] ^= 0x01;
		return tampered;
	}

	private static byte[] appendByte(final byte[] bytes) {
		final byte[] tampered = Arrays.copyOf(bytes, bytes.length + 1);
		tampered[bytes.length] = 0x2A;
		return tampered;
	}

	private static byte[] stripTag(final byte[] bytes) {
		return Arrays.copyOf(bytes, bytes.length - GCM_TAG_BYTE_LENGTH);
	}
}
