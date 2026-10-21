/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools;

import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validateCiphertextSize;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validatePlaintextSize;
import static ch.post.it.evoting.tools.EncryptionDecryptionService.Mode.DECRYPT;
import static ch.post.it.evoting.tools.EncryptionDecryptionService.Mode.ENCRYPT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService;

@DisplayName("EncryptionDecryptionService.run")
class EncryptionDecryptionServiceTest {

	private static final char[] PASSWORD = "Password_Password_123456".toCharArray();
	private static final String TEMP_FILE_SUFFIX = ".part";
	private static final String CIPHER_FINALISATION_FAILURE_MESSAGE = "Error finalising cipher";

	private static Random random;
	private static StreamableSymmetricEncryptionDecryptionService symmetricService;

	@TempDir
	private Path workingDirectory;

	private Path plaintextFile;
	private Path encryptedFile;
	private Path decryptedFile;

	private EncryptionDecryptionService encryptionService;
	private EncryptionDecryptionService decryptionService;

	@BeforeAll
	static void setUpAll() {
		random = RandomFactory.createRandom();
		symmetricService = new StreamableSymmetricEncryptionDecryptionService(random, Argon2Factory.createArgon2(Argon2Profile.TEST));
	}

	@BeforeEach
	void setUp() throws IOException {
		plaintextFile = workingDirectory.resolve("plaintext.txt");
		encryptedFile = workingDirectory.resolve("encrypted.bin");
		decryptedFile = workingDirectory.resolve("decrypted.txt");

		final String content = random.genRandomString(32, Base64Alphabet.getInstance());
		Files.writeString(plaintextFile, content);

		encryptionService = new EncryptionDecryptionService(symmetricService, ENCRYPT, PASSWORD, null, plaintextFile, encryptedFile);
		decryptionService = new EncryptionDecryptionService(symmetricService, DECRYPT, PASSWORD, null, encryptedFile, decryptedFile);
	}

	@Test
	@DisplayName("encrypts then decrypts back to the original plaintext")
	void encryptThenDecryptRestoresPlaintext() throws IOException {
		encryptionService.run();

		assertTrue(Files.exists(encryptedFile));
		assertFalse(Arrays.equals(Files.readAllBytes(plaintextFile), Files.readAllBytes(encryptedFile)));

		decryptionService.run();

		assertArrayEquals(Files.readAllBytes(plaintextFile), Files.readAllBytes(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("successful encryption leaves no temporary file behind")
	void successfulEncryptionLeavesNoTempFile() throws IOException {
		encryptionService.run();

		assertTrue(Files.exists(encryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("successful decryption leaves no temporary file behind")
	void successfulDecryptionLeavesNoTempFile() throws IOException {
		encryptionService.run();

		decryptionService.run();

		assertTrue(Files.exists(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("an I/O failure removes the temporary file and leaves no target")
	void ioFailureRemovesTempFileAndLeavesNoTarget() throws IOException {
		final Path sourceDirectory = Files.createDirectory(workingDirectory.resolve("source-as-directory"));

		assertThrowsExactly(UncheckedIOException.class,
				() -> new EncryptionDecryptionService(symmetricService, ENCRYPT, PASSWORD, null, sourceDirectory, encryptedFile).run());

		assertFalse(Files.exists(encryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("a runtime failure removes the temporary file and leaves no target")
	void runtimeFailureRemovesTempFileAndLeavesNoTarget() throws IOException {
		final StreamableSymmetricEncryptionDecryptionService failingService =
				new StreamableSymmetricEncryptionDecryptionService(random, Argon2Factory.createArgon2(Argon2Profile.TEST)) {
					@Override
					public InputStream getStreamPlaintext(final InputStream inputStream, final char[] password,
							final ImmutableByteArray associatedData) {
						throw new IllegalStateException("Simulated decryption failure.");
					}
				};

		assertThrowsExactly(IllegalStateException.class,
				() -> new EncryptionDecryptionService(failingService, DECRYPT, PASSWORD, null, plaintextFile, decryptedFile).run());

		assertFalse(Files.exists(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("an already existing target file throws IllegalStateException")
	void existingTargetFileThrows() throws IOException {
		Files.createFile(encryptedFile);

		final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
				() -> new EncryptionDecryptionService(symmetricService, ENCRYPT, PASSWORD, null, plaintextFile, encryptedFile).run());

		assertEquals("The given target file already exists. [path: %s]".formatted(encryptedFile), exception.getMessage());
	}

	@Test
	@DisplayName("a missing source file throws IllegalStateException")
	void missingSourceFileThrows() {
		final Path missingSource = workingDirectory.resolve("missing.txt");

		final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
				() -> new EncryptionDecryptionService(symmetricService, ENCRYPT, PASSWORD, null, missingSource, encryptedFile).run());

		assertEquals("The given source file does not exist. [path: %s]".formatted(missingSource), exception.getMessage());
	}

	@Test
	@DisplayName("a bit flip of the ciphertext throws UncheckedIOException")
	void bitFlipOfCiphertextThrows() throws IOException {
		encryptionService.run();

		final byte[] ciphertext = Files.readAllBytes(encryptedFile);
		ciphertext[ciphertext.length - 1] ^= 0x01;
		Files.write(encryptedFile, ciphertext);

		final UncheckedIOException exception = assertThrowsExactly(UncheckedIOException.class, decryptionService::run);
		assertEquals(CIPHER_FINALISATION_FAILURE_MESSAGE, exception.getCause().getMessage());

		assertFalse(Files.exists(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("a truncation of the ciphertext throws UncheckedIOException")
	void truncatedCiphertextThrows() throws IOException {
		encryptionService.run();

		final byte[] ciphertext = Files.readAllBytes(encryptedFile);
		Files.write(encryptedFile, Arrays.copyOf(ciphertext, ciphertext.length - 1));

		final UncheckedIOException exception = assertThrowsExactly(UncheckedIOException.class, decryptionService::run);
		assertEquals(CIPHER_FINALISATION_FAILURE_MESSAGE, exception.getCause().getMessage());

		assertFalse(Files.exists(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("a wrong password throws UncheckedIOException")
	void wrongPasswordThrows() throws IOException {
		encryptionService.run();

		final EncryptionDecryptionService wrongPasswordDecryptionService = new EncryptionDecryptionService(symmetricService, DECRYPT,
				"Different_Password_123456".toCharArray(), null, encryptedFile, decryptedFile);

		final UncheckedIOException exception = assertThrowsExactly(UncheckedIOException.class, wrongPasswordDecryptionService::run);
		assertEquals(CIPHER_FINALISATION_FAILURE_MESSAGE, exception.getCause().getMessage());

		assertFalse(Files.exists(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("encryption validates the plaintext size before creating the target")
	void encryptValidatesPlaintextSizeBeforeCreatingTarget() throws IOException {
		try (final MockedStatic<StreamableSymmetricEncryptionDecryptionService> mockedService = mockStatic(
				StreamableSymmetricEncryptionDecryptionService.class)) {
			mockedService.when(() -> validatePlaintextSize(plaintextFile)).thenThrow(FailedValidationException.class);

			assertThrowsExactly(FailedValidationException.class, encryptionService::run);
			mockedService.verify(() -> validatePlaintextSize(plaintextFile));
		}

		assertFalse(Files.exists(encryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	@Test
	@DisplayName("decryption validates the ciphertext size before creating the target")
	void decryptValidatesCiphertextSizeBeforeCreatingTarget() throws IOException {
		Files.createFile(encryptedFile);
		try (final MockedStatic<StreamableSymmetricEncryptionDecryptionService> mockedService = mockStatic(
				StreamableSymmetricEncryptionDecryptionService.class)) {
			mockedService.when(() -> validateCiphertextSize(encryptedFile)).thenThrow(FailedValidationException.class);

			assertThrowsExactly(FailedValidationException.class, decryptionService::run);
			mockedService.verify(() -> validateCiphertextSize(encryptedFile));
		}

		assertFalse(Files.exists(decryptedFile));
		assertNoLeftoverTempFile(workingDirectory);
	}

	private static void assertNoLeftoverTempFile(final Path directory) throws IOException {
		try (final Stream<Path> entries = Files.list(directory)) {
			assertFalse(entries.anyMatch(path -> path.getFileName().toString().endsWith(TEMP_FILE_SUFFIX)),
					"A temporary file was left behind. [directory: %s]".formatted(directory));
		}
	}
}
