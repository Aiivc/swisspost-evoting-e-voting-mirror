/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.collectdataverifier;

import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validatePlaintextSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService;
import ch.post.it.evoting.securedatamanager.shared.process.CompressionService;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;

@DisplayName("VerifierCollectorService collectDataset with")
class VerifierCollectorServiceTest {

	private static final char[] PASSWORD = "Password_Password_123456".toCharArray();
	private static final String ELECTION_EVENT_SEED = "NE_20231124_TT05";

	private final String electionEventId = UUIDGenerator.getInstance().generate();

	private FileSystemService fileSystemService;
	private CollectFileSystemService collectFileSystemService;
	private PathResolver pathResolver;
	private Path outputDirectory;

	@TempDir
	private Path tempDir;

	@BeforeEach
	void setUp() throws IOException {
		fileSystemService = spy(new FileSystemService());
		collectFileSystemService = mock(CollectFileSystemService.class);
		outputDirectory = Files.createDirectory(tempDir.resolve("output"));
		pathResolver = mock(PathResolver.class);
		when(pathResolver.resolveVerifierOutputPath()).thenReturn(outputDirectory);
	}

	@Test
	@DisplayName("the plaintext size is validated before any encryption")
	void validatesPlaintextSize() throws IOException {
		final StreamableSymmetricEncryptionDecryptionService encryptionService = mock(StreamableSymmetricEncryptionDecryptionService.class);
		final VerifierCollectorService verifierCollectorService = createVerifierCollectorService(encryptionService);
		try (final MockedStatic<StreamableSymmetricEncryptionDecryptionService> mockedService = mockStatic(
				StreamableSymmetricEncryptionDecryptionService.class)) {
			mockedService.when(() -> validatePlaintextSize(anyLong())).thenThrow(FailedValidationException.class);

			assertThrowsExactly(FailedValidationException.class, () -> verifierCollectorService.collectDataset(VerifierExportType.TALLY, electionEventId));
			mockedService.verify(() -> validatePlaintextSize(anyLong()));
		}

		verify(encryptionService, never()).genStreamCiphertext(any(), any(), any(), any());
		assertEquals(0, listOutputDirectory().length);
		assertTemporaryDirectoryDeleted();
	}

	private VerifierCollectorService createVerifierCollectorService(final StreamableSymmetricEncryptionDecryptionService encryptionService) {
		return new VerifierCollectorService(pathResolver, new CompressionService(), collectFileSystemService, mock(VerifierDatasetManifestService.class),
				encryptionService, PASSWORD, ELECTION_EVENT_SEED, fileSystemService);
	}

	private Path[] listOutputDirectory() throws IOException {
		try (final Stream<Path> files = Files.list(outputDirectory)) {
			return files.toArray(Path[]::new);
		}
	}

	private void assertTemporaryDirectoryDeleted() {
		final ArgumentCaptor<Path> temporaryDirectory = ArgumentCaptor.forClass(Path.class);
		verify(fileSystemService).deleteDirectory(temporaryDirectory.capture());
		assertFalse(Files.exists(temporaryDirectory.getValue()));
	}
}
