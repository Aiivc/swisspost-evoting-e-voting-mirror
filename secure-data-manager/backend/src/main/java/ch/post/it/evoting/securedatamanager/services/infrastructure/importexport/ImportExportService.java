/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.importexport;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;

@Service
public class ImportExportService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportService.class);

	private final ImportExportFileSystemService filesystemService;
	private final ImportExportOrientDbService orientDbService;
	private final CompressionService compressionService;
	private final char[] importExportZipPassword;

	public ImportExportService(final CompressionService compressionService,
			final ImportExportOrientDbService orientDbService,
			final ImportExportFileSystemService filesystemService,
			@Value("${import.export.zip.password}")
			final char[] importExportZipPassword) {
		this.compressionService = compressionService;
		this.orientDbService = orientDbService;
		this.filesystemService = filesystemService;
		this.importExportZipPassword = importExportZipPassword;
	}

	public void importSdmData(final InputStream inputStream) {
		checkNotNull(inputStream);
		final Path unzipDirectory = unzip(inputStream);
		final Path sdmDirectory = unzipDirectory.resolve(Constants.SDM_DIR_NAME);

		importOrientDb(unzipDirectory);
		filesystemService.importFileSystem(sdmDirectory);

		deleteDirectory(unzipDirectory);
	}

	private static void deleteDirectory(final Path directory) {
		try {
			FileSystemUtils.deleteRecursively(directory);
		} catch (final IOException e) {
			LOGGER.warn("Fail to remove directory. [directory: {}]", directory);
		}
	}

	private Path unzip(final InputStream inputStream) {
		try {
			final Path unzipDirectory = createTemporaryDirectory();
			compressionService.unzipToDirectory(inputStream, importExportZipPassword, unzipDirectory);
			return unzipDirectory;
		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot unzip the file.", e);
		}
	}

	private void importOrientDb(final Path directory) {
		try {
			final Path dbDump = directory.resolve(Constants.DBDUMP_FILE_NAME);
			orientDbService.importOrientDb(dbDump);
		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot import orient DB.", e);
		}
	}

	public StreamingResponseBody exportSdmData(final String electionEventId, final char[] keystorePassword) {
		validateUUID(electionEventId);
		checkNotNull(keystorePassword);

		final Path zipDirectory = createTemporaryDirectory();
		final Path filesystem = zipDirectory.resolve(Constants.SDM_DIR_NAME);

		final StreamingResponseBody responseStream;
		try {
			Files.createDirectories(filesystem);

			exportOrientDb(zipDirectory, electionEventId, keystorePassword);
			filesystemService.exportFileSystem(electionEventId, filesystem);
			responseStream = compressionService.zipDirectory(zipDirectory, importExportZipPassword);
		} catch (final IOException e) {
			throw new UncheckedIOException("Error during export.", e);
		}

		return responseStream;
	}

	private static Path createTemporaryDirectory() {
		try {
			final Path temporaryDirectory = Files.createTempDirectory(UUID.randomUUID().toString()).toAbsolutePath();

			LOGGER.info("Temporary directory created. [path: {}]", temporaryDirectory);

			return temporaryDirectory;
		} catch (final IOException e) {
			throw new UncheckedIOException("Unable to create temporary directory", e);
		}
	}

	private void exportOrientDb(final Path directory, final String electionEventId, final char[] keystorePassword) {
		try {
			final Path dbDump = directory.resolve(Constants.DBDUMP_FILE_NAME);
			orientDbService.exportOrientDb(dbDump, electionEventId, keystorePassword);
		} catch (final IOException | ResourceNotFoundException e) {
			throw new IllegalStateException("Cannot export orient DB.", e);
		}
	}
}
