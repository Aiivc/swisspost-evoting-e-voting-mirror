/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.securedatamanager.commons.Constants.NULL_ELECTION_EVENT_ID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.ReturnCodesMappingTablePayload;

/**
 * Service which uploads return codes mapping table payload files to the voter portal.
 */
@Service
public class ReturnCodesMappingTablePayloadUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesMappingTablePayloadUploadService.class);

	private final ReturnCodesMappingTablePayloadService returnCodesMappingTablePayloadService;
	private final ReturnCodesMappingTablePayloadUploadRepository returnCodesMappingTablePayloadUploadRepository;

	public ReturnCodesMappingTablePayloadUploadService(
			final ReturnCodesMappingTablePayloadService returnCodesMappingTablePayloadService,
			final ReturnCodesMappingTablePayloadUploadRepository returnCodesMappingTablePayloadUploadRepository
	) {
		this.returnCodesMappingTablePayloadService = returnCodesMappingTablePayloadService;
		this.returnCodesMappingTablePayloadUploadRepository = returnCodesMappingTablePayloadUploadRepository;
	}

	/**
	 * Uploads the available return codes mapping tables to the voter portal.
	 *
	 * @param electionEventId, the election event id. Must be non-null and a valid UUID.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 */
	public void uploadReturnCodesMappingTable(final String electionEventId, final String verificationCardSetId) {
		if (NULL_ELECTION_EVENT_ID.equals(electionEventId)) {
			LOGGER.info("No election event available");
			return;
		}

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		LOGGER.info("Uploading return codes mapping table payload... [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		final ReturnCodesMappingTablePayload returnCodesMappingTablePayload = returnCodesMappingTablePayloadService.load(electionEventId,
				verificationCardSetId);

		returnCodesMappingTablePayloadUploadRepository.uploadReturnCodesMappingTable(electionEventId, verificationCardSetId,
				returnCodesMappingTablePayload);
		LOGGER.info("Successfully uploaded return codes mapping table payloads. [electionEventId: {}]", electionEventId);
	}

}
