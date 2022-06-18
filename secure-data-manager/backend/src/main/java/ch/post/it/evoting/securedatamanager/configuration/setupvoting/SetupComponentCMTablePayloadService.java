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
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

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
	 * Persists a {@link SetupComponentCMTablePayload}.
	 *
	 * @param payload, the payload to be saved. Must be non-null.
	 * @throws NullPointerException if the payload is null.
	 */
	public void save(final SetupComponentCMTablePayload payload) {
		checkNotNull(payload);
		setupComponentCMTablePayloadFileRepository.save(payload);
		LOGGER.info("Return codes mapping table successfully saved. [electionEventId: {}, verificationCardSetId: {}]", payload.getElectionEventId(),
				payload.getVerificationCardSetId());
	}

	/**
	 * Loads the {@link SetupComponentCMTablePayload} for the given the election event and verification card set.
	 *
	 * @param electionEventId,       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId, the verification card set id. Must be non-null and a valid UUID.
	 * @return a {@link SetupComponentCMTablePayload}.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 * @throws IllegalStateException     if the requested setup component CMTable payload is not present.
	 */
	public SetupComponentCMTablePayload load(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(
						electionEventId, verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Requested setup component CMTable payload is not present. [electionEventId: %s, verificationCardSetId: %s]",
								electionEventId, verificationCardSetId)));
	}

}
