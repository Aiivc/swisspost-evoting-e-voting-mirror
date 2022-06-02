/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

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
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

/**
 * Allows performing operations with the long vote cast return codes allow list payload. The long vote cast return codes allow list payload is
 * persisted/retrieved to/from the file system of the SDM, in its workspace.
 */
@Repository
public class LongVoteCastReturnCodesAllowListPayloadFileRepository {
	@VisibleForTesting
	static final String PAYLOAD_FILE_NAME = "longVoteCastReturnCodesAllowListPayload" + Constants.JSON;

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListPayloadFileRepository.class);

	private final ObjectMapper objectMapper;
	private final PathResolver pathResolver;

	public LongVoteCastReturnCodesAllowListPayloadFileRepository(final ObjectMapper objectMapper, final PathResolver pathResolver) {
		this.objectMapper = objectMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Persists a long vote cast return codes allow list payload to the file system.
	 *
	 * @param longVoteCastReturnCodesAllowListPayload the long vote cast return codes allow list payload to persist. Must be non-null.
	 * @return the path where the long vote cast return codes allow list payload has been successfully persisted.
	 * @throws NullPointerException if {@code longVoteCastReturnCodesAllowListPayload} is null.
	 * @throws UncheckedIOException if the serialization of the long vote cast return codes allow list payload fails.
	 */
	public Path save(final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload) {
		checkNotNull(longVoteCastReturnCodesAllowListPayload);

		final String electionEventId = longVoteCastReturnCodesAllowListPayload.getElectionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesAllowListPayload.getVerificationCardSetId();

		final Path verificationCardSetPath = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		final Path payloadPath = verificationCardSetPath.resolve(PAYLOAD_FILE_NAME);

		try {
			final byte[] payloadBytes = objectMapper.writeValueAsBytes(longVoteCastReturnCodesAllowListPayload);

			final Path writePath = Files.write(payloadPath, payloadBytes);
			LOGGER.debug("Successfully persisted long vote cast return codes allow list payload. [electionEventId: {}, path: {}]", electionEventId,
					payloadPath);

			return writePath;
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize long vote cast return codes allow list payload. [electionEventId: %s, path: %s]",
							electionEventId,
							payloadPath), e);
		}
	}

	/**
	 * Checks if the long vote cast return codes allow list payload file exists for the given election event id and verification card set id.
	 *
	 * @param electionEventId       the election event id to check. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return {@code true} if the long vote cast return codes allow list payload file exists, {@code false} otherwise.
	 * @throws NullPointerException      if {@code electionEventId} or {@code verificationCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is not a valid UUID.
	 */
	public boolean existsByElectionEventIdAndVerificationCardSetId(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final Path verificationCardSetPath = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		final Path payloadPath = verificationCardSetPath.resolve(PAYLOAD_FILE_NAME);
		LOGGER.debug(
				"Checking long vote cast return codes allow list payload file existence. [electionEventId: {}, verificationCardSetId: {}, path: {}]",
				electionEventId, verificationCardSetId, payloadPath);

		return Files.exists(payloadPath);
	}

	/**
	 * Retrieves from the file system a long vote cast return codes allow list payload by election event id and verification card set id.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the long vote cast return codes allow list payload with the given ids or {@link Optional#empty} if none found.
	 * @throws NullPointerException      if {@code electionEventId} or {@code verificationCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is not a valid UUID.
	 * @throws UncheckedIOException      if the deserialization of the long vote cast return codes allow list payload fails.
	 */
	public Optional<LongVoteCastReturnCodesAllowListPayload> findByElectionEventIdAndVerificationCardSetId(final String electionEventId,
			final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final Path verificationCardSetPath = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		final Path payloadPath = verificationCardSetPath.resolve(PAYLOAD_FILE_NAME);

		if (!Files.exists(payloadPath)) {
			LOGGER.debug(
					"Requested long vote cast return codes allow list payload does not exist. [electionEventId: {}, verificationCardSetId: {}, path: {}]",
					electionEventId, verificationCardSetId, payloadPath);
			return Optional.empty();
		}

		try {
			return Optional.of(objectMapper.readValue(payloadPath.toFile(), LongVoteCastReturnCodesAllowListPayload.class));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format(
							"Failed to deserialize long vote cast return codes allow list payload. [electionEventId: %s, verificationCardSetId: %s, path: %s]",
							electionEventId, verificationCardSetId, payloadPath), e);
		}
	}

}
