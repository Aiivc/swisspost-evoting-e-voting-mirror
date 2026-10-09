/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayloadChunks;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Allows to generate and persist {@link SetupComponentCMTablePayload}.
 */
@Service
public class SetupComponentCMTablePayloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentCMTablePayloadService.class);

	private final SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepository;

	public SetupComponentCMTablePayloadService(final SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepository) {
		this.setupComponentCMTablePayloadFileRepository = setupComponentCMTablePayloadFileRepository;
	}

	/**
	 * Persists a list of {@link SetupComponentCMTablePayload}.
	 *
	 * @param setupComponentCMTablePayloadChunks, the payloads to be saved. Must be non-null.
	 * @throws NullPointerException any payload is null.
	 */
	public void save(final SetupComponentCMTablePayloadChunks setupComponentCMTablePayloadChunks) {
		checkNotNull(setupComponentCMTablePayloadChunks);

		setupComponentCMTablePayloadChunks.payloads().stream()
				.parallel()
				.forEach(setupComponentCMTablePayloadFileRepository::save);

		LOGGER.info("Return codes mapping table successfully saved. [electionEventId: {}, verificationCardSetId: {}, chunkCount: {}]",
				setupComponentCMTablePayloadChunks.getElectionEventId(), setupComponentCMTablePayloadChunks.getVerificationCardSetId(),
				setupComponentCMTablePayloadChunks.getChunkCount());
	}

	/**
	 * Loads a {@link SetupComponentCMTablePayload} for the {@code electionEventId}, {@code verificationCardSetId} and {@code chunkId}.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @param chunkId               the chunk id. Must greater than or equal to 0.
	 * @return the setup component CMTable payload.
	 * @throws FailedValidationException if either {@code electionEventId} or {@code verificationCardSetId} is no a valid UUID.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws IllegalArgumentException  if {@code chunkId} is negative.
	 * @throws IllegalStateException     if no payload is found.
	 */
	public SetupComponentCMTablePayload load(final String electionEventId, final String verificationCardSetId, final int chunkId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkArgument(chunkId >= 0, "The chunk id must be a positive number. [chunkId: %s]", chunkId);

		return setupComponentCMTablePayloadFileRepository
				.findByElectionEventIdAndVerificationCardSetId(electionEventId, verificationCardSetId, chunkId)
				.orElseThrow(() -> new IllegalStateException(
						"Requested setup component CMTable payload is not present. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]"
								.formatted(electionEventId, verificationCardSetId, chunkId)));
	}

	/**
	 * Gets the number of setup component CMTable chunks for the {@code electionEventId} and {@code verificationCardSetId}.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the number of chunks of the setup component CMTable.
	 * @throws FailedValidationException if either {@code electionEventId} or {@code verificationCardSetId} is no a valid UUID.
	 * @throws NullPointerException      if any parameter is null.
	 */
	public int getChunkCount(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return setupComponentCMTablePayloadFileRepository.count(electionEventId, verificationCardSetId);
	}

	/**
	 * Gets the size in bytes of the setup component CMTable payload for the {@code electionEventId} and {@code verificationCardSetId}.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the size in bytes of the setup component CMTable payload.
	 * @throws FailedValidationException if either {@code electionEventId} or {@code verificationCardSetId} is no a valid UUID.
	 * @throws NullPointerException      if any parameter is null.
	 */
	public long getPayloadSize(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return setupComponentCMTablePayloadFileRepository.getPayloadSize(electionEventId, verificationCardSetId);
	}

}
