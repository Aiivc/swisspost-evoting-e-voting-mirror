/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.collectdataverifier;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.VERIFIER_DATASET_MANIFEST;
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

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;

@Service
public class VerifierDatasetManifestService {
	private static final Logger LOGGER = LoggerFactory.getLogger(VerifierDatasetManifestService.class);

	private final ObjectMapper objectMapper;
	private final String buildVersion;

	public VerifierDatasetManifestService(
			final ObjectMapper objectMapper,
			@Value("${build.version}")
			final String buildVersion) {
		this.objectMapper = objectMapper;
		this.buildVersion = buildVersion;
	}

	/**
	 * Creates a manifest file for the Verifier dataset, containing metadata about the election event and export type, and writes it to the specified
	 * zip directory.
	 *
	 * @param electionEventId the ID of the election event for which the manifest is being created, must be a valid UUID.
	 * @param verifierExportType      the type of data being exported, must not be null.
	 * @param zipDirectory    the path to the directory where the manifest file will be written, must not be null.
	 * @throws FailedValidationException if the election event ID is not a valid UUID.
	 * @throws NullPointerException      if any of the parameters is null.
	 * @throws IllegalArgumentException  if the zip directory does not exist or is not a directory.
	 */
	public void createManifest(final String electionEventId, final VerifierExportType verifierExportType, final Path zipDirectory) {
		validateUUID(electionEventId);
		checkNotNull(verifierExportType);
		checkNotNull(zipDirectory);
		checkArgument(Files.exists(zipDirectory) && Files.isDirectory(zipDirectory), "Zip directory must exist and be a directory.");

		LOGGER.debug("Creating verifier dataset manifest... [electionEventId: {}, verifierExportType: {}]", electionEventId, verifierExportType);

		final VerifierDatasetManifest manifest = new VerifierDatasetManifest(electionEventId, buildVersion, verifierExportType);
		try {
			final Path datasetPath = zipDirectory.resolve(verifierExportType.rootPath());
			Files.createDirectories(datasetPath);
			Files.write(datasetPath.resolve(VERIFIER_DATASET_MANIFEST), objectMapper.writeValueAsBytes(manifest));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Cannot write the manifest file. [electionEventId: %s, verifierExportType: %s]", electionEventId, verifierExportType), e);
		}

		LOGGER.info("Verifier dataset manifest created. [electionEventId: {}, verifierExportType: {}]", electionEventId, verifierExportType);
	}

}
