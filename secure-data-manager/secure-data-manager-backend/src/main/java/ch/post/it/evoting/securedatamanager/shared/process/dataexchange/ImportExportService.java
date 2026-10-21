/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validateCiphertextSize;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validatePlaintextSize;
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
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.PasswordValidation;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService;
import ch.post.it.evoting.evotinglibraries.toolbox.OutputToInputStreamConverter;
import ch.post.it.evoting.securedatamanager.shared.process.CompressionService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class ImportExportService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportService.class);
	private static final ImmutableByteArray ASSOCIATED_DATA = ImmutableByteArray.EMPTY;
	private static final String FILE_NAME_PATTERN = "export-[%s]-%s-%s.sdm"; // export-[StepNumber]-{Seed}-{timestamp].sdm
	private static final String FILE_NAME_PARTIAL_PATTERN = "export-partial-[%s]-%s-%s.sdm"; // export-partial-[StepNumber]-{Seed}-{timestamp].sdm
	public static final String EXCHANGE_INDEX_MUST_BE_POSITIVE = "Exchange index must be positive.";

	private final PathResolver pathResolver;
	private final FileSystemService fileSystemService;
	private final CompressionService compressionService;
	private final ElectionEventService electionEventService;
	private final ImportExportDatabaseService importExportDatabaseService;
	private final ImportExportManifestService importExportManifestService;
	private final ImportExportFileSystemService importExportFileSystemService;
	private final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService;
	private final String electionEventSeed;
	private final char[] importExportZipPassword;

	public ImportExportService(
			final PathResolver pathResolver,
			final FileSystemService fileSystemService,
			final CompressionService compressionService,
			final ElectionEventService electionEventService,
			final ImportExportDatabaseService importExportDatabaseService,
			final ImportExportManifestService importExportManifestService,
			final ImportExportFileSystemService importExportFileSystemService,
			final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService,
			@Value("${sdm.election-event-seed}")
			final String electionEventSeed,
			@Value("${sdm.process.data-exchange.zip-password}")
			final char[] importExportZipPassword) {
		this.pathResolver = pathResolver;
		this.fileSystemService = fileSystemService;
		this.compressionService = compressionService;
		this.electionEventService = electionEventService;
		this.importExportDatabaseService = importExportDatabaseService;
		this.importExportManifestService = importExportManifestService;
		this.importExportFileSystemService = importExportFileSystemService;
		this.symmetricEncryptionDecryptionService = symmetricEncryptionDecryptionService;
		this.electionEventSeed = validateSeed(electionEventSeed);
		this.importExportZipPassword = PasswordValidation.validate(importExportZipPassword, "import export zip", StandardCharsets.ISO_8859_1);
	}

	/**
	 * Import the election event data from the given file path and exchange index.
	 *
	 * @param exchangeIndex the exchange index of the import step. Must be positive.
	 * @param importPath    the path of the file to import. Must be non-null and must exist.
	 * @throws IllegalArgumentException  if the import path does not exist or if the exchange index is negative.
	 * @throws NullPointerException      if the import path is null.
	 * @throws IllegalStateException     if the import content does not match the current election event, the current election event seed or the
	 *                                   current import step.
	 * @throws FailedValidationException if the import file exceeds the maximum size supported by AES-GCM.
	 */
	public void importElectionEventData(final int exchangeIndex, final Path importPath) {
		checkArgument(exchangeIndex >= 0, EXCHANGE_INDEX_MUST_BE_POSITIVE);
		checkNotNull(importPath);
		checkArgument(Files.exists(importPath), "The import file does not exist.");
		validateCiphertextSize(importPath);

		final Path temporaryDirectory = fileSystemService.createTemporaryDirectory();
		final Path decryptedZip = temporaryDirectory.resolve("import.zip");
		final Path unzippedDirectory = temporaryDirectory.resolve("unzipped");
		try {
			Files.createDirectory(unzippedDirectory);

			// Decrypt fully to a temporary file first to ensure the GCM tag is verified
			try (final InputStream inputStream = Files.newInputStream(importPath);
					final InputStream decryptedStream = symmetricEncryptionDecryptionService.getStreamPlaintext(inputStream,
							importExportZipPassword, ASSOCIATED_DATA);
					final OutputStream decryptedOutputStream = Files.newOutputStream(decryptedZip)) {
				decryptedStream.transferTo(decryptedOutputStream);
			}

			try (final InputStream decryptedZipStream = Files.newInputStream(decryptedZip)) {
				unzipTo(decryptedZipStream, unzippedDirectory);
			}

			final ImportExportManifest manifest = importExportManifestService.readManifest(unzippedDirectory);
			LOGGER.debug("Manifest read. [electionEventId: {}, exchangeIndex: {}]", manifest.electionEventId(), manifest.exchangeIndex());

			// Check if the import step exists
			final WorkflowStep importStepFromManifest = WorkflowStep.getImportStep(manifest.exchangeIndex());
			checkNotNull(importStepFromManifest, IMPORT_STEP_NOT_EXIST_MESSAGE + " [manifestExchangeIndex: %s] " + manifest.exchangeIndex());

			// Check if the import step matches the current import step
			checkState(exchangeIndex == manifest.exchangeIndex(),
					IMPORT_CONTENT_NOT_MATCH_CURRENT_IMPORT_STEP_MESSAGE + " [currentImportStep: %s, manifestImportStep: %s]",
					WorkflowStep.getImportStep(exchangeIndex), importStepFromManifest);

			// Check if the election event matches the current election event
			final String electionEventId = this.electionEventService.findElectionEventId();
			if (electionEventId != null) {
				checkState(electionEventId.equals(manifest.electionEventId()),
						IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_MESSAGE + ". [electionEventId: %s, manifestElectionEventId: %s]",
						electionEventId, manifest.electionEventId());
			}

			// Check if the import matches the current seed.
			checkState(electionEventSeed.equals(manifest.electionEventSeed()),
					IMPORT_CONTENT_NOT_MATCH_CURRENT_ELECTION_EVENT_SEED_MESSAGE + ". [electionEventSeed: %s, manifestElectionEventSeed: %s]",
					electionEventSeed, manifest.electionEventSeed());

			importExportDatabaseService.importDatabase(unzippedDirectory);
			importExportFileSystemService.importFileSystem(unzippedDirectory);

		} catch (final IOException e) {
			throw new UncheckedIOException(CANNOT_UNZIP_FILE_MESSAGE, e);
		} finally {
			fileSystemService.deleteDirectory(temporaryDirectory);
		}
	}

	/**
	 * Export the election event data for the given election event ID and exchange index.
	 *
	 * @param electionEventId the election event ID for which the data should be exported. Must be a valid UUID.
	 * @param exchangeIndex   the exchange index of the export step. Must be positive.
	 * @throws FailedValidationException if the election event ID is not a valid UUID or if the exported data exceeds the maximum size supported by
	 *                                   AES-GCM. No export file is created in the latter case.
	 * @throws IllegalArgumentException  if the exchange index is negative.
	 */
	public void exportElectionEventData(final String electionEventId, final int exchangeIndex) {
		validateUUID(electionEventId);
		checkArgument(exchangeIndex >= 0, EXCHANGE_INDEX_MUST_BE_POSITIVE);

		final Path temporaryExportDirectoryPath = fileSystemService.createTemporaryDirectory();

		// Create export manifest.
		final int convertedExchangeIndex = convertExchangeIndex(exchangeIndex);
		importExportManifestService.createManifest(electionEventId, convertedExchangeIndex, temporaryExportDirectoryPath);
		LOGGER.debug("Manifest created. [electionEventId: {}, exchangeIndex: {}]", electionEventId, convertedExchangeIndex);

		try {
			importExportDatabaseService.exportDatabase(temporaryExportDirectoryPath, electionEventId);
			importExportFileSystemService.exportFileSystem(electionEventId, temporaryExportDirectoryPath, exchangeIndex);

			validatePlaintextSize(compressionService.estimateZipSize(temporaryExportDirectoryPath));

			final Path finalExportDirectoryPath = pathResolver.resolveOutputPath();
			final Path finalExportFilePath = finalExportDirectoryPath.resolve(getExportFilename(exchangeIndex, true));
			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter();
					final InputStream zipInputStream = converter.convert(os -> {
						try {
							compressionService.zipDirectory(os, temporaryExportDirectoryPath);
						} catch (final IOException e) {
							throw new UncheckedIOException("Error during export zipping.", e);
						}
					});
					final OutputStream outputStream = new FileOutputStream(finalExportFilePath.toString())) {
				symmetricEncryptionDecryptionService.genStreamCiphertext(outputStream, zipInputStream, importExportZipPassword, ASSOCIATED_DATA);
			}
		} catch (final IOException e) {
			throw new UncheckedIOException("Error during export.", e);
		} finally {
			fileSystemService.deleteDirectory(temporaryExportDirectoryPath);
		}
	}

	/**
	 * Get the export filename for the given exchange index, with an optional export time included in the filename.
	 *
	 * @param exchangeIndex  the exchange index of the export step. Must be positive.
	 * @param withExportTime a boolean indicating whether the export time should be included in the filename. If true, the export time will be
	 *                       included in the filename; if false, a wildcard will be used instead.
	 * @return the export filename for the given exchange index, with an optional export time included in the filename.
	 * @throws IllegalArgumentException if the exchange index is negative.
	 */
	public String getExportFilename(final int exchangeIndex, final boolean withExportTime) {
		checkArgument(exchangeIndex >= 0, EXCHANGE_INDEX_MUST_BE_POSITIVE);
		final String exportTime;
		if (withExportTime) {
			final LocalDateTime timestamp = LocalDateTimeUtils.now();
			final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_PATTERN);
			exportTime = timestamp.format(timeFormatter);
		} else {
			exportTime = "*";
		}

		// The exchange index 50 is used for partial exports. It is converted to 5.
		if (exchangeIndex == 50) {
			final int convertedExchangeIndex = convertExchangeIndex(exchangeIndex);
			return String.format(FILE_NAME_PARTIAL_PATTERN, convertedExchangeIndex, electionEventSeed, exportTime);
		}
		return String.format(FILE_NAME_PATTERN, exchangeIndex, electionEventSeed, exportTime);
	}

	// Unzip the given input stream to the target directory.
	private void unzipTo(final InputStream inputStream, final Path targetDirectory) {
		try {
			compressionService.unzipToDirectory(inputStream, targetDirectory);
		} catch (final IOException e) {
			throw new UncheckedIOException(CANNOT_UNZIP_FILE_MESSAGE, e);
		}
	}

	// The exchange index 50 is used for partial exports.
	// It is converted to 5 for the export filename, to be consistent with the workflow step numbering.
	private int convertExchangeIndex(final int exchangeIndex) {
		if (exchangeIndex == 50) {
			return 5;
		}
		return exchangeIndex;
	}
}
