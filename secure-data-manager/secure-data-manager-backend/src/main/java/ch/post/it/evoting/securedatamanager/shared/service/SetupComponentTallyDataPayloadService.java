/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.configuration.SetupComponentTallyDataPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.repository.SetupComponentTallyDataPayloadFileRepository;

/**
 * Allows saving, retrieving and finding setup component tally data payloads.
 */
@Service
public class SetupComponentTallyDataPayloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentTallyDataPayloadService.class);

	private final SetupComponentTallyDataPayloadFileRepository setupComponentTallyDataPayloadFileRepository;

	public SetupComponentTallyDataPayloadService(final SetupComponentTallyDataPayloadFileRepository setupComponentTallyDataPayloadFileRepository) {
		this.setupComponentTallyDataPayloadFileRepository = setupComponentTallyDataPayloadFileRepository;
	}

	/**
	 * Saves a setup component tally data payload in the corresponding election event folder.
	 *
	 * @param setupComponentTallyDataPayload the setup component tally data payload to save. Must be non-null.
	 * @throws NullPointerException if {@code setupComponentTallyDataPayload} is null.
	 */
	public void save(final SetupComponentTallyDataPayload setupComponentTallyDataPayload) {
		checkNotNull(setupComponentTallyDataPayload);

		setupComponentTallyDataPayloadFileRepository.save(setupComponentTallyDataPayload);

		LOGGER.info("Saved setup component tally data payload. [electionEventId: {}, verificationCardSetId: {}]",
				setupComponentTallyDataPayload.getElectionEventId(), setupComponentTallyDataPayload.getVerificationCardSetId());
	}

	/**
	 * Checks if the setup component tally data payload is present for the given election event id.
	 *
	 * @param electionEventId       the election event id to check. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return {@code true} if the setup component tally data payload is present, {@code false} otherwise.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any input is not a valid UUID.
	 */
	public boolean exist(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return setupComponentTallyDataPayloadFileRepository.existsById(electionEventId, verificationCardSetId);
	}

	/**
	 * Loads the setup component tally data payload for the given {@code electionEventId}.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the setup component tally data payload for this {@code electionEventId}.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any input is not a valid UUID.
	 */
	@Cacheable("cantonConfigTallys")
	public SetupComponentTallyDataPayload load(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final SetupComponentTallyDataPayload setupComponentTallyDataPayload =
				setupComponentTallyDataPayloadFileRepository.findById(electionEventId, verificationCardSetId)
						.orElseThrow(() -> new IllegalStateException(String.format(
								"Requested setup component tally data payload is not present. [electionEventId: %s, verificationCardSetId: %s]",
								electionEventId, verificationCardSetId)));

		LOGGER.info("Loaded setup component tally data payload. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		return setupComponentTallyDataPayload;
	}

}
