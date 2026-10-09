/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CANNOT_READ_MANIFEST_FILE_MESSAGE;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.Constants;

import tools.jackson.databind.json.JsonMapper;

@Service
public class ImportExportManifestService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportManifestService.class);

	private final String electionEventSeed;
	private final tools.jackson.databind.json.JsonMapper objectMapper;

	public ImportExportManifestService(
			final JsonMapper jsonMapper,
			@Value("${sdm.election-event-seed}")
			final String electionEventSeed) {
		this.objectMapper = jsonMapper;
		this.electionEventSeed = validateSeed(electionEventSeed);
	}

	/**
	 * Creates a manifest file for the export process, containing metadata about the election event and exchange index, and writes it to the specified
	 * zip directory.
	 * @param electionEventId the ID of the election event for which the manifest is being created, must be a valid UUID.
	 * @param exchangeIndex the index of the data exchange, used to determine the workflow step for the export process, must be non-negative.
	 * @param zipDirectory the path to the directory where the manifest file will be written, must not be null.
	 * @throws FailedValidationException if the election event ID is not a valid UUID.
	 * @throws IllegalArgumentException if the exchange index is negative.
	 * @throws NullPointerException if any of the parameters is null.
	 */
	public void createManifest(final String electionEventId, final int exchangeIndex, final Path zipDirectory) {
		validateUUID(electionEventId);
		checkArgument(exchangeIndex >= 0, "Exchange index must be positive.");
		checkNotNull(zipDirectory);

		LOGGER.debug("Creating export manifest... [electionEventId: {}, exchangeIndex: {}]", electionEventId, exchangeIndex);

		final ImportExportManifest manifest = new ImportExportManifest(electionEventId, electionEventSeed, exchangeIndex);
		try {
			Files.write(zipDirectory.resolve(Constants.IMPORT_EXPORT_MANIFEST), objectMapper.writeValueAsBytes(manifest));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Cannot write the manifest file. [electionEventId: %s, exchangeIndex: %s]", electionEventId, exchangeIndex), e);
		}
	}

	/**
	 * Reads the manifest file for the import process from the specified unzip directory and returns its content as an {@link ImportExportManifest} object.
	 * @param unzipDirectory the path to the directory where the manifest file is located, must not be null.
	 * @return the content of the manifest file as an {@link ImportExportManifest} object.
	 * @throws NullPointerException if the unzip directory is null.
	 */
	public ImportExportManifest readManifest(final Path unzipDirectory) {
		checkNotNull(unzipDirectory);

		LOGGER.debug("Reading manifest... [unzipDirectory: {}]", unzipDirectory);
		
		try {
			return objectMapper.readValue(Files.readAllBytes(unzipDirectory.resolve(Constants.IMPORT_EXPORT_MANIFEST)), ImportExportManifest.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(CANNOT_READ_MANIFEST_FILE_MESSAGE, e);
		}
	}
}
