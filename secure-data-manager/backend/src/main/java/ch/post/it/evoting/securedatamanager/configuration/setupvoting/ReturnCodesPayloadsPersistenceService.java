/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.ReturnCodesMappingTablePayload;
import ch.post.it.evoting.domain.configuration.VoterReturnCodesPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;

@Service
public class ReturnCodesPayloadsPersistenceService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesPayloadsPersistenceService.class);

	private final VoterReturnCodesPayloadService voterReturnCodesPayloadService;
	private final ReturnCodesMappingTablePayloadService returnCodesMappingTablePayloadService;
	private final LongVoteCastReturnCodesAllowListPayloadService longVoteCastReturnCodesAllowListPayloadService;

	public ReturnCodesPayloadsPersistenceService(
			final VoterReturnCodesPayloadService voterReturnCodesPayloadService,
			final ReturnCodesMappingTablePayloadService returnCodesMappingTablePayloadService,
			final LongVoteCastReturnCodesAllowListPayloadService longVoteCastReturnCodesAllowListPayloadService) {
		this.voterReturnCodesPayloadService = voterReturnCodesPayloadService;
		this.returnCodesMappingTablePayloadService = returnCodesMappingTablePayloadService;
		this.longVoteCastReturnCodesAllowListPayloadService = longVoteCastReturnCodesAllowListPayloadService;
	}

	/**
	 * Persists on the file system the following payloads:
	 * <ul>
	 *     <li>Return Codes Mapping Table payload</li>
	 *     <li>Voter Return Codes payload</li>
	 *     <li>Long vote cast return codes allow list payload</li>
	 * </ul>
	 *
	 * @param electionEventId                         the election event id. Must be non-null and a valid UUID.
	 * @param votingCardSetId                         the voting card set id. Must be non-null and a valid UUID.
	 * @param returnCodesMappingTablePayload          the {@link ReturnCodesMappingTablePayload}. Must be non-null.
	 * @param voterReturnCodesPayload                 the {@link VoterReturnCodesPayload}. Must be non-null.
	 * @param longVoteCastReturnCodesAllowListPayload the {@link LongVoteCastReturnCodesAllowListPayload}. Must be non-null.
	 * @throws NullPointerException      if any of the input is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code votingCardSetId} is invalid.
	 */
	public void save(final String electionEventId, final String votingCardSetId, final ReturnCodesMappingTablePayload returnCodesMappingTablePayload,
			final VoterReturnCodesPayload voterReturnCodesPayload,
			final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload) {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);
		checkNotNull(returnCodesMappingTablePayload);
		checkNotNull(voterReturnCodesPayload);
		checkNotNull(longVoteCastReturnCodesAllowListPayload);

		returnCodesMappingTablePayloadService.save(returnCodesMappingTablePayload);
		LOGGER.info("Return codes mapping table payload successfully persisted. [electionEventId: {}, votingCardSetId: {}]", electionEventId,
				votingCardSetId);

		voterReturnCodesPayloadService.save(voterReturnCodesPayload, votingCardSetId);
		LOGGER.info("Voter return codes payload successfully persisted. [electionEventId: {}, votingCardSetId: {}]", electionEventId,
				votingCardSetId);

		final String verificationCardSetId = longVoteCastReturnCodesAllowListPayload.getVerificationCardSetId();
		longVoteCastReturnCodesAllowListPayloadService.save(longVoteCastReturnCodesAllowListPayload);
		LOGGER.info("Long vote cast return codes allow list payload successfully persisted. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);
	}

}
