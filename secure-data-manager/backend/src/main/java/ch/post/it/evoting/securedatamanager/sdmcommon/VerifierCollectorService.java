/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import ch.post.it.evoting.evotinglibraries.domain.encryption.StreamedEncryptionDecryptionService;
import ch.post.it.evoting.evotinglibraries.domain.validations.PasswordValidation;
import ch.post.it.evoting.securedatamanager.sdmcommon.importexport.CompressionService;
import ch.post.it.evoting.securedatamanager.sdmcommon.importexport.ImportExportFileSystemService;

@Service
public class VerifierCollectorService {
	private static final Logger LOGGER = LoggerFactory.getLogger(VerifierCollectorService.class);
	private static final byte[] ASSOCIATED_DATA = new byte[] {};

	private final CompressionService compressionService;
	private final StreamedEncryptionDecryptionService streamedEncryptionDecryptionService;
	private final ImportExportFileSystemService importExportFileSystemService;

	private final char[] verifierExportZipPassword;

	public VerifierCollectorService(
			final CompressionService compressionService,
			final StreamedEncryptionDecryptionService streamedEncryptionDecryptionService,
			final ImportExportFileSystemService importExportFileSystemService,
			@Value("${verifier.export.zip.password}")
			final char[] verifierExportZipPassword) {
		this.compressionService = compressionService;
		this.streamedEncryptionDecryptionService = streamedEncryptionDecryptionService;
		this.importExportFileSystemService = importExportFileSystemService;
		this.verifierExportZipPassword = verifierExportZipPassword;
		PasswordValidation.validate(this.verifierExportZipPassword, "verifier export zip");
	}

	public void collect(final OutputStream outputStream, final String electionEventId) {
		checkNotNull(outputStream);
		validateUUID(electionEventId);

		final Path zipDirectory = createTemporaryDirectory();

		try {
			importExportFileSystemService.collectForVerifier(electionEventId, zipDirectory);

			try (final PipedOutputStream zipPipedOutputStream = new PipedOutputStream();
					final PipedInputStream zipPipedInputStream = new PipedInputStream(zipPipedOutputStream)) {
				final Thread t = new Thread(() -> {
					try {
						compressionService.zipDirectory(zipPipedOutputStream, zipDirectory);
					} catch (final IOException e) {
						throw new UncheckedIOException(e);
					}
				});
				t.start();

				streamedEncryptionDecryptionService.encrypt(outputStream, zipPipedInputStream, verifierExportZipPassword, ASSOCIATED_DATA);
			}
		} catch (final IOException e) {
			throw new UncheckedIOException("Error during export.", e);
		}

		deleteDirectory(zipDirectory);
	}

	private static Path createTemporaryDirectory() {
		try {
			final Path temporaryDirectory = Files.createTempDirectory(UUID.randomUUID().toString()).toAbsolutePath();

			LOGGER.info("Temporary directory for verifier export created. [path: {}]", temporaryDirectory);

			return temporaryDirectory;
		} catch (final IOException e) {
			throw new UncheckedIOException("Unable to create temporary directory for verifier export.", e);
		}
	}

	private static void deleteDirectory(final Path directory) {
		try {
			FileSystemUtils.deleteRecursively(directory);
		} catch (final IOException e) {
			LOGGER.warn("Fail to remove temporary directory for verifier export. [directory: {}]", directory);
		}
	}

}
