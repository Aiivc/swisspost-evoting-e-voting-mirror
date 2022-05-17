/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.ElectoralBoardKeyPairPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

/**
 * Allows performing operations with the electoral board key pair payload. The electoral board key pair payload is persisted/retrieved to/from the
 * file system of the SDM, in its workspace.
 */
@Repository
public class ElectoralBoardKeyPairPayloadFileRepository {
	@VisibleForTesting
	static final String PAYLOAD_FILE_NAME = "electoralBoardKeyPairPayload.json";

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardKeyPairPayloadFileRepository.class);

	private final ObjectMapper objectMapper;
	private final PathResolver pathResolver;

	public ElectoralBoardKeyPairPayloadFileRepository(final ObjectMapper objectMapper, final PathResolver pathResolver) {
		this.objectMapper = objectMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Persists an electoral board key pair payload to the file system.
	 *
	 * @param electoralBoardKeyPairPayload the electoral board key pair payload to persist. Must be non-null.
	 * @return the path where the electoral board key pair payload has been successfully persisted.
	 * @throws NullPointerException if {@code electoralBoardKeyPairPayload} is null.
	 * @throws UncheckedIOException if the serialization of the electoral board key pair payload fails.
	 */
	public Path save(final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload) {
		checkNotNull(electoralBoardKeyPairPayload);

		final String electionEventId = electoralBoardKeyPairPayload.getElectionEventId();

		final Path offlinePath = pathResolver.resolveOfflinePath(electionEventId);
		final Path payloadPath = offlinePath.resolve(PAYLOAD_FILE_NAME);

		try {
			final byte[] payloadBytes = objectMapper.writeValueAsBytes(electoralBoardKeyPairPayload);

			final Path writePath = Files.write(payloadPath, payloadBytes);
			LOGGER.debug("Successfully persisted electoral board key pair payload. [electionEventId: {}, path: {}]", electionEventId, payloadPath);

			return writePath;
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize electoral board key pair payload. [electionEventId: %s, path: %s]", electionEventId,
							payloadPath), e);
		}
	}

	/**
	 * Checks if the electoral board key pair payload file exists for the given {@code electionEventId}.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the electoral board key pair payload file exists, {@code false} otherwise.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public boolean existsById(final String electionEventId) {
		validateUUID(electionEventId);

		final Path offlinePath = pathResolver.resolveOfflinePath(electionEventId);
		final Path payloadPath = offlinePath.resolve(PAYLOAD_FILE_NAME);
		LOGGER.debug("Checking electoral board key pair payload file existence. [electionEventId: {}, path: {}]", electionEventId, payloadPath);

		return Files.exists(payloadPath);
	}

	/**
	 * Retrieves from the file system an electoral board key pair payload by election event id.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the electoral board key pair payload with the given id or {@link Optional#empty} if none found.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 * @throws UncheckedIOException      if the deserialization of the electoral board key pair payload fails.
	 */
	public Optional<ElectoralBoardKeyPairPayload> findById(final String electionEventId) {
		validateUUID(electionEventId);

		final Path offlinePath = pathResolver.resolveOfflinePath(electionEventId);
		final Path payloadPath = offlinePath.resolve(PAYLOAD_FILE_NAME);

		if (!Files.exists(payloadPath)) {
			LOGGER.debug("Requested electoral board key pair payload does not exist. [electionEventId: {}, path: {}]", electionEventId, payloadPath);
			return Optional.empty();
		}

		try {
			return Optional.of(objectMapper.readValue(payloadPath.toFile(), ElectoralBoardKeyPairPayload.class));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize electoral board key pair payload. [electionEventId: %s, path: %s]", electionEventId,
							payloadPath), e);
		}
	}

}
