/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.ReturnCodesMappingTablePayload;

/**
 * Allows to generate and persist {@link ReturnCodesMappingTablePayload}.
 */
@Service
public class ReturnCodesMappingTablePayloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesMappingTablePayloadService.class);

	private final ReturnCodesMappingTablePayloadFileRepository returnCodesMappingTablePayloadFileRepository;

	public ReturnCodesMappingTablePayloadService(final ReturnCodesMappingTablePayloadFileRepository returnCodesMappingTablePayloadFileRepository) {
		this.returnCodesMappingTablePayloadFileRepository = returnCodesMappingTablePayloadFileRepository;
	}

	/**
	 * Persists a {@link ReturnCodesMappingTablePayload}.
	 *
	 * @param payload, the payload to be saved. Must be non-null.
	 * @throws NullPointerException if the payload is null.
	 */
	public void save(final ReturnCodesMappingTablePayload payload) {
		checkNotNull(payload);
		returnCodesMappingTablePayloadFileRepository.save(payload);
		LOGGER.info("Return codes mapping table successfully saved. [electionEventId: {}, verificationCardSetId: {}]", payload.getElectionEventId(),
				payload.getVerificationCardSetId());
	}

	/**
	 * Loads the {@link ReturnCodesMappingTablePayload} for the given the election event and verification card set.
	 *
	 * @param electionEventId,       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId, the verification card set id. Must be non-null and a valid UUID.
	 * @return a {@link ReturnCodesMappingTablePayload}.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 * @throws IllegalStateException     if the requested return codes mapping table payload is not present.
	 */
	public ReturnCodesMappingTablePayload load(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return returnCodesMappingTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(
						electionEventId, verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Requested return codes mapping table payload is not present. [electionEventId: %s, verificationCardSetId: %s]",
								electionEventId, verificationCardSetId)));
	}

}
