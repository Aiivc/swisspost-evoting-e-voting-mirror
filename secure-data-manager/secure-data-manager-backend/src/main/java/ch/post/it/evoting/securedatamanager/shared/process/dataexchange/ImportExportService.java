/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import ch.post.it.evoting.evotinglibraries.domain.encryption.StreamedEncryptionDecryptionService;
import ch.post.it.evoting.evotinglibraries.domain.validations.PasswordValidation;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.process.ImportExportFileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.CompressionService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@Service
public class ImportExportService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportService.class);
	private static final byte[] ASSOCIATED_DATA = new byte[] {};
	private final CompressionService compressionService;
	private final ElectionEventService electionEventService;
	private final ImportExportOrientDbService importExportOrientDbService;
	private final ImportExportFileSystemService importExportFileSystemService;
	private final StreamedEncryptionDecryptionService streamedEncryptionDecryptionService;
	private final char[] importExportZipPassword;
	private final Path sdmOutputFolderPath;

	public ImportExportService(
			final CompressionService compressionService,
			final ElectionEventService electionEventService,
			final ImportExportOrientDbService importExportOrientDbService,
			final ImportExportFileSystemService importExportFileSystemService,
			final StreamedEncryptionDecryptionService streamedEncryptionDecryptionService,
			@Value("${sdm.output.folder.path}")
			final Path sdmOutputFolderPath,
			@Value("${import.export.zip.password}")
			final char[] importExportZipPassword
	) {
		this.compressionService = compressionService;
		this.electionEventService = electionEventService;
		this.importExportOrientDbService = importExportOrientDbService;
		this.importExportFileSystemService = importExportFileSystemService;
		this.streamedEncryptionDecryptionService = streamedEncryptionDecryptionService;
		this.sdmOutputFolderPath = sdmOutputFolderPath;
		this.importExportZipPassword = importExportZipPassword;
		PasswordValidation.validate(this.importExportZipPassword, "import export zip");
	}

	public void importSdmData(final InputStream inputStream) {
		checkNotNull(inputStream);
		try (final InputStream decryptedStream = streamedEncryptionDecryptionService.decrypt(inputStream, importExportZipPassword, ASSOCIATED_DATA)) {
			final Path unzipDirectory = unzip(decryptedStream);
			final Path sdmDirectory = unzipDirectory.resolve(Constants.SDM_DIR_NAME);

			importOrientDb(unzipDirectory);
			importExportFileSystemService.importFileSystem(sdmDirectory);

			deleteDirectory(unzipDirectory);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public void exportSdmData(final OutputStream outputStream, final String electionEventId) {
		checkNotNull(outputStream);
		validateUUID(electionEventId);

		final Path zipDirectory = createTemporaryDirectory();
		final Path filesystem = zipDirectory.resolve(Constants.SDM_DIR_NAME);

		try {
			Files.createDirectories(filesystem);

			exportOrientDb(zipDirectory, electionEventId);
			importExportFileSystemService.exportFileSystem(electionEventId, filesystem);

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
				streamedEncryptionDecryptionService.encrypt(outputStream, zipPipedInputStream, importExportZipPassword, ASSOCIATED_DATA);
			}
		} catch (final IOException e) {
			throw new UncheckedIOException("Error during export.", e);
		}
		deleteDirectory(zipDirectory);
	}

	public void exportElectionEventData(final String electionEventId, final int exchangeIndex) {
		validateUUID(electionEventId);

		final Path zipDirectory = createTemporaryDirectory();
		final Path filesystem = zipDirectory.resolve(Constants.SDM_DIR_NAME);

		try {
			Files.createDirectories(filesystem);

			exportOrientDb(zipDirectory, electionEventId);
			importExportFileSystemService.exportFileSystem(electionEventId, filesystem);

			final String electionEventExportFilename = getExportFilename(electionEventId, exchangeIndex, null);
			final Path filePath = sdmOutputFolderPath.resolve(electionEventExportFilename);
			
			try (final PipedOutputStream zipPipedOutputStream = new PipedOutputStream();
					final PipedInputStream zipPipedInputStream = new PipedInputStream(zipPipedOutputStream);
					final OutputStream outputStream = new FileOutputStream(filePath.toString())) {
				final Thread t = new Thread(() -> {
					try {
						compressionService.zipDirectory(zipPipedOutputStream, zipDirectory);
					} catch (final IOException e) {
						throw new UncheckedIOException(e);
					}
				});
				t.start();
				streamedEncryptionDecryptionService.encrypt(outputStream, zipPipedInputStream, importExportZipPassword, ASSOCIATED_DATA);
			}
		} catch (final IOException e) {
			throw new UncheckedIOException("Error during export.", e);
		}

		deleteDirectory(zipDirectory);
	}

	public String getSdmOutputFolderPath() {
		return sdmOutputFolderPath.toString();
	}

	public String getExportFilename(final String electionEventId, final int exchangeIndex, final String exportDate) {
		final String electionEventAlias = electionEventService.getElectionEventAlias(electionEventId);
		checkState(!StringUtils.isBlank(electionEventAlias), "The election event alias is blank. [electionEventId: %s]", electionEventId);

		final String exportTime;
		if (exportDate == null) {
			final LocalDateTime timestamp = LocalDateTime.now();
			final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
			exportTime = timestamp.format(timeFormatter);
		} else {
			exportTime = exportDate;
		}

		return String.format("export-[%s]-%s-%s.sdm", exchangeIndex, electionEventAlias, exportTime);
	}

	private void deleteDirectory(final Path directory) {
		try {
			FileSystemUtils.deleteRecursively(directory);
		} catch (final IOException e) {
			LOGGER.warn("Fail to remove directory. [directory: {}]", directory);
		}
	}

	private Path unzip(final InputStream inputStream) {
		try {
			final Path unzipDirectory = createTemporaryDirectory();
			compressionService.unzipToDirectory(inputStream, unzipDirectory);
			return unzipDirectory;
		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot unzip the file.", e);
		}
	}

	private void importOrientDb(final Path directory) {
		try {
			final Path dbDump = directory.resolve(Constants.DBDUMP_FILE_NAME);
			importExportOrientDbService.importOrientDb(dbDump);
		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot import orient DB.", e);
		}
	}

	private Path createTemporaryDirectory() {
		try {
			final Path temporaryDirectory = Files.createTempDirectory(UUID.randomUUID().toString()).toAbsolutePath();

			LOGGER.info("Temporary directory created. [path: {}]", temporaryDirectory);

			return temporaryDirectory;
		} catch (final IOException e) {
			throw new UncheckedIOException("Unable to create temporary directory", e);
		}
	}

	private void exportOrientDb(final Path directory, final String electionEventId) {
		try {
			final Path dbDump = directory.resolve(Constants.DBDUMP_FILE_NAME);
			importExportOrientDbService.exportOrientDb(dbDump, electionEventId);
		} catch (final IOException | ResourceNotFoundException e) {
			throw new IllegalStateException("Cannot export orient DB.", e);
		}
	}
}
