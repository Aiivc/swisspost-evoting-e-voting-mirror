/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;

/**
 * Allows saving, retrieving and finding existing long vote cast return codes allow list payloads.
 */
@Service
public class LongVoteCastReturnCodesAllowListPayloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListPayloadService.class);

	private final LongVoteCastReturnCodesAllowListPayloadFileRepository longVoteCastReturnCodesAllowListPayloadFileRepository;

	public LongVoteCastReturnCodesAllowListPayloadService(
			final LongVoteCastReturnCodesAllowListPayloadFileRepository longVoteCastReturnCodesAllowListPayloadFileRepository) {
		this.longVoteCastReturnCodesAllowListPayloadFileRepository = longVoteCastReturnCodesAllowListPayloadFileRepository;
	}

	/**
	 * Saves a long vote cast return codes allow list payload in the corresponding verification card set folder.
	 *
	 * @param longVoteCastReturnCodesAllowListPayload the election event context payload to save.
	 * @throws NullPointerException if {@code longVoteCastReturnCodesAllowListPayload} is null.
	 */
	public void save(final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload) {
		checkNotNull(longVoteCastReturnCodesAllowListPayload);

		final String electionEventId = longVoteCastReturnCodesAllowListPayload.getElectionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesAllowListPayload.getVerificationCardSetId();

		longVoteCastReturnCodesAllowListPayloadFileRepository.save(longVoteCastReturnCodesAllowListPayload);
		LOGGER.info("Saved long vote cast return codes allow list payload. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);
	}

	/**
	 * Checks if the long vote cast return codes allow list payload is present for the given election event id and verification card set id.
	 *
	 * @param electionEventId       the election event id to check. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return {@code true} if the long vote cast return codes allow list payload is present, {@code false} otherwise.
	 * @throws NullPointerException      if {@code electionEventId} or {@code verificationCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is not a valid UUID.
	 */
	public boolean exist(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(electionEventId,
				verificationCardSetId);
	}

	/**
	 * Loads the long vote cast return codes allow list payload for the given election event id and verification card set id.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the long vote cast return codes allow list payload for this {@code electionEventId} and {@code verificationCardSetId}.
	 * @throws NullPointerException      if {@code electionEventId} or {@code verificationCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is not a valid UUID.
	 */
	public LongVoteCastReturnCodesAllowListPayload load(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(electionEventId,
						verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(String.format(
						"Requested long vote cast return codes allow list payload is not present. [electionEventId: %s, verificationCardSetId: %s]",
						electionEventId, verificationCardSetId)));
	}

}
