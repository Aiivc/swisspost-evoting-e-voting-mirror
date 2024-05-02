/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_READ_MANIFEST_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_UNZIP_FILE_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.DATE_TIME_FORMAT_PATTERN;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_SEED_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP_MESSAGE;
import static ch.post.it.evoting.securedatamanager.shared.Constants.IMPORT_STEP_NOT_EXIST_MESSAGE;
import static com.google.common.base.Preconditions.checkArgument;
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
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.evotinglibraries.domain.encryption.StreamedEncryptionDecryptionService;
import ch.post.it.evoting.evotinglibraries.domain.validations.PasswordValidation;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.process.CompressionService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.ImportExportFileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class ImportExportService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportService.class);
	private static final byte[] ASSOCIATED_DATA = new byte[] {};

	private final String electionEventSeed;
	private final PathResolver pathResolver;
	private final CompressionService compressionService;
	private final ElectionEventService electionEventService;
	private final ImportExportOrientDbService importExportOrientDbService;
	private final ImportExportFileSystemService importExportFileSystemService;
	private final StreamedEncryptionDecryptionService streamedEncryptionDecryptionService;
	private final char[] importExportZipPassword;
	private final ObjectMapper objectMapper;
	private final ElectionEventRepository electionEventRepository;

	public ImportExportService(
			@Value("${sdm.election.event.seed}")
			final String electionEventSeed,
			final PathResolver pathResolver,
			final CompressionService compressionService,
			final ElectionEventService electionEventService,
			final ImportExportOrientDbService importExportOrientDbService,
			final ImportExportFileSystemService importExportFileSystemService,
			final StreamedEncryptionDecryptionService streamedEncryptionDecryptionService,
			@Value("${import.export.zip.password}")
			final char[] importExportZipPassword,
			final ObjectMapper objectMapper,
			final ElectionEventRepository electionEventRepository) {
		this.electionEventSeed = validateSeed(electionEventSeed);
		this.pathResolver = pathResolver;
		this.compressionService = compressionService;
		this.electionEventService = electionEventService;
		this.importExportOrientDbService = importExportOrientDbService;
		this.importExportFileSystemService = importExportFileSystemService;
		this.streamedEncryptionDecryptionService = streamedEncryptionDecryptionService;
		this.importExportZipPassword = importExportZipPassword;
		this.objectMapper = objectMapper;
		this.electionEventRepository = electionEventRepository;
		PasswordValidation.validate(this.importExportZipPassword, "import export zip");
	}

	public void importElectionEventData(final int exchangeIndex, final Path importPath) {
		checkNotNull(importPath);
		checkArgument(Files.exists(importPath), "The import file does not exist.");

		try (final InputStream inputStream = Files.newInputStream(importPath);
				final InputStream decryptedStream = streamedEncryptionDecryptionService.decrypt(inputStream, importExportZipPassword,
						ASSOCIATED_DATA)) {

			final Path unzipDirectory = unzip(decryptedStream);

			final ImportExportManifest manifest = readManifest(unzipDirectory);
			LOGGER.debug("Manifest read. [electionEventId: {}, exchangeIndex: {}]", manifest.electionEventId(), manifest.exchangeIndex());

			// Check if the import step exists
			final WorkflowStep importStepFromManifest = WorkflowStep.getImportStep(manifest.exchangeIndex());
			checkNotNull(importStepFromManifest, IMPORT_STEP_NOT_EXIST_MESSAGE + " [manifestExchangeIndex: %s] " + manifest.exchangeIndex());

			// Check if the import step matches the current import step
			checkState(exchangeIndex == manifest.exchangeIndex(),
					IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP_MESSAGE + " [currentImportStep: %s, manifestImportStep: %s]",
					WorkflowStep.getImportStep(exchangeIndex), importStepFromManifest);

			// Check if the election event matches the current election event
			final List<String> electionEventIds = this.electionEventRepository.listIds();
			if (!electionEventIds.isEmpty()) {
				final String electionEventId = electionEventIds.get(0);
				checkState(electionEventId.equals(manifest.electionEventId()),
						IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_MESSAGE + ". [electionEventId: %s, manifestElectionEventId: %s]",
						electionEventId, manifest.electionEventId());
			}

			// Check if the import matches the current seed.
			checkState(electionEventSeed.equals(manifest.electionEventSeed()),
					IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_SEED_MESSAGE + ". [electionEventSeed: %s, manifestElectionEventSeed: %s]",
					electionEventSeed, manifest.electionEventSeed());

			importOrientDb(unzipDirectory);
			importExportFileSystemService.importFileSystem(unzipDirectory);

			deleteDirectory(unzipDirectory);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public void exportElectionEventData(final String electionEventId, final int exchangeIndex) {
		validateUUID(electionEventId);

		final Path zipDirectory = createTemporaryDirectory();

		createManifest(electionEventId, exchangeIndex, zipDirectory);
		LOGGER.debug("Manifest created. [electionEventId: {}, exchangeIndex: {}]", electionEventId, exchangeIndex);

		try {
			exportOrientDb(zipDirectory, electionEventId);
			importExportFileSystemService.exportFileSystem(electionEventId, zipDirectory, exchangeIndex);

			final String electionEventExportFilename = getExportFilename(electionEventId, exchangeIndex, null);
			final Path filePath = pathResolver.resolveOutputPath().resolve(electionEventExportFilename);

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

	public String getExportFilename(final String electionEventId, final int exchangeIndex, final String exportDate) {
		final String electionEventAlias = validateNonBlankUCS(electionEventService.getElectionEventAlias(electionEventId));

		final String exportTime;
		if (exportDate == null) {
			final LocalDateTime timestamp = LocalDateTime.now();
			final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_PATTERN);
			exportTime = timestamp.format(timeFormatter);
		} else {
			exportTime = exportDate;
		}

		return String.format("export-[%s]-%s-%s.sdm", exchangeIndex, electionEventAlias, exportTime);
	}

	private void createManifest(final String electionEventId, final int exchangeIndex, final Path zipDirectory) {
		final ImportExportManifest manifest = new ImportExportManifest(electionEventId, electionEventSeed, exchangeIndex);
		try {
			Files.write(zipDirectory.resolve(Constants.IMPORT_EXPORT_MANIFEST), objectMapper.writeValueAsBytes(manifest));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Cannot write the manifest file. [electionEventId: %s, exchangeIndex: %s]", electionEventId, exchangeIndex), e);
		}
	}

	private ImportExportManifest readManifest(final Path unzipDirectory) {
		try {
			return objectMapper.readValue(Files.readAllBytes(unzipDirectory.resolve(Constants.IMPORT_EXPORT_MANIFEST)), ImportExportManifest.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(CANNOT_READ_MANIFEST_FILE_MESSAGE, e);
		}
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
			throw new UncheckedIOException(CANNOT_UNZIP_FILE_MESSAGE, e);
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
