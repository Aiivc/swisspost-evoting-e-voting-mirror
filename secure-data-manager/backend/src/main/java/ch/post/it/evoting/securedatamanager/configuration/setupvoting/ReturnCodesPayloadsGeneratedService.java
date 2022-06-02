/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkState;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

import java.math.BigInteger;
import java.security.SignatureException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.configuration.ReturnCodesMappingTablePayload;
import ch.post.it.evoting.domain.configuration.VoterReturnCodes;
import ch.post.it.evoting.domain.configuration.VoterReturnCodesPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.task.ExecutionTaskService;
import ch.post.it.evoting.securedatamanager.task.ExecutionTaskType;

@Service
public class ReturnCodesPayloadsGeneratedService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesPayloadsGeneratedService.class);

	private final BallotService ballotService;
	private final BallotBoxRepository ballotBoxRepository;
	private final ExecutionTaskService executionTaskService;
	private final VotingCardSetRepository votingCardSetRepository;
	private final VotingCardSetDataGenerationService votingCardSetDataGenerationService;
	private final ReturnCodesPayloadsPersistenceService returnCodesPayloadsPersistenceService;
	private final ApplicationEventPublisher applicationEventPublisher;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	public ReturnCodesPayloadsGeneratedService(
			final BallotService ballotService,
			final BallotBoxRepository ballotBoxRepository,
			final ExecutionTaskService executionTaskService,
			final VotingCardSetRepository votingCardSetRepository,
			final VotingCardSetDataGenerationService votingCardSetDataGenerationService,
			final ReturnCodesPayloadsPersistenceService returnCodesPayloadsPersistenceService,
			final ApplicationEventPublisher applicationEventPublisher,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystoreService<Alias> signatureKeystoreService) {
		this.ballotService = ballotService;
		this.ballotBoxRepository = ballotBoxRepository;
		this.executionTaskService = executionTaskService;
		this.votingCardSetRepository = votingCardSetRepository;
		this.votingCardSetDataGenerationService = votingCardSetDataGenerationService;
		this.returnCodesPayloadsPersistenceService = returnCodesPayloadsPersistenceService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.applicationEventPublisher = applicationEventPublisher;
	}

	/**
	 * Generates and persists on the file system the following payloads:
	 * <ul>
	 *     <li>Return Codes Mapping Table payload</li>
	 *     <li>Voter Return Codes payload</li>
	 *     <li>Long vote cast return codes allow list payload</li>
	 * </ul>
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param votingCardSetId the voting card set id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if {@code electionEventId} or {@code votingCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code votingCardSetId} is invalid.
	 */
	public void generate(final String electionEventId, final String votingCardSetId) {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		executionTaskService.executeTask(votingCardSetId, ExecutionTaskType.RETURN_CODES_PAYLOADS, "Return codes payloads generation task",
				() -> generateAndSavePayloads(electionEventId, votingCardSetId));
	}

	/**
	 * This method is asynchronously executed through the {@link ExecutionTaskService}.
	 */
	private void generateAndSavePayloads(final String electionEventId, final String votingCardSetId) {
		LOGGER.info("Generating return codes payloads... [electionEventId: {}, votingCardSetId: {}]", electionEventId, votingCardSetId);

		// ReturnCodesGenerationOutput
		final ReturnCodesGenerationOutput returnCodesGenerationOutput = votingCardSetDataGenerationService.generate(electionEventId, votingCardSetId);

		// Return Codes Mapping Table payload
		final ReturnCodesMappingTablePayload returnCodesMappingTablePayload = new ReturnCodesMappingTablePayload.Builder()
				.setElectionEventId(returnCodesGenerationOutput.getElectionEventId())
				.setVerificationCardSetId(returnCodesGenerationOutput.getVerificationCardSetId())
				.setReturnCodesMappingTable(returnCodesGenerationOutput.getReturnCodesMappingTable())
				.build();

		final CryptoPrimitivesPayloadSignature signature =
				signPayload(returnCodesMappingTablePayload, electionEventId, returnCodesGenerationOutput.getVerificationCardSetId());

		returnCodesMappingTablePayload.setSignature(signature);

		LOGGER.info("Successfully signed return codes mapping table payload [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, returnCodesGenerationOutput.getVerificationCardSetId());

		// Voter Return Codes payload
		final VoterReturnCodesPayload voterReturnCodesPayload = generateVoterReturnCodesPayload(votingCardSetId, returnCodesGenerationOutput);

		// Long vote cast return codes allow list payload
		final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload =
				generateLongVoteCastReturnCodesAllowListPayload(returnCodesGenerationOutput);

		// Persist the payloads
		returnCodesPayloadsPersistenceService.save(returnCodesGenerationOutput.getElectionEventId(), votingCardSetId, returnCodesMappingTablePayload,
				voterReturnCodesPayload, longVoteCastReturnCodesAllowListPayload);

		final VotingCardSetGenerationStatusEvent votingCardSetGenerationStatusEvent = new VotingCardSetGenerationStatusEvent.Builder()
				.setElectionEventId(electionEventId)
				.setVotingCardSetId(votingCardSetId)
				.setGenerationType(GenerationType.EXECUTION_TASK).build();
		applicationEventPublisher.publishEvent(votingCardSetGenerationStatusEvent);
		LOGGER.debug("ExecutionTask generation event is published. [votingCardSetId: {}]", votingCardSetId);

		LOGGER.info("Return codes payloads are successfully generated and persisted. [electionEventId: {}, votingCardSetId: {}]",
				returnCodesGenerationOutput.getElectionEventId(), votingCardSetId);
	}

	private VoterReturnCodesPayload generateVoterReturnCodesPayload(final String votingCardSetId,
			final ReturnCodesGenerationOutput returnCodesGenerationOutput) {
		final String electionEventId = returnCodesGenerationOutput.getElectionEventId();
		final String verificationCardSetId = returnCodesGenerationOutput.getVerificationCardSetId();
		final Ballot ballot = getBallot(electionEventId, votingCardSetId);
		final List<BigInteger> encodedVotingOptions = ballot.getEncodedVotingOptions();
		final List<String> verificationCardIds = returnCodesGenerationOutput.getVerificationCardIds();
		final List<String> shortVoteCastReturnCodes = returnCodesGenerationOutput.getShortVoteCastReturnCodes();
		final List<List<String>> shortChoiceReturnCodesList = returnCodesGenerationOutput.getShortChoiceReturnCodes();

		final List<VoterReturnCodes> voterReturnCodes = IntStream.range(0, verificationCardIds.size())
				.mapToObj(i -> {
					final List<String> shortChoiceReturnCodes = shortChoiceReturnCodesList.get(i);

					// Keep the encoded voting options order in choiceReturnCodesToEncodedVotingOptions map
					final Map<String, Integer> choiceReturnCodesToEncodedVotingOptions = new LinkedHashMap<>();
					for (int j = 0; j < encodedVotingOptions.size(); j++) {
						choiceReturnCodesToEncodedVotingOptions.put(shortChoiceReturnCodes.get(j), encodedVotingOptions.get(j).intValue());
					}

					return new VoterReturnCodes.Builder()
							.setVerificationCardId(verificationCardIds.get(i))
							.setVoteCastReturnCode(shortVoteCastReturnCodes.get(i))
							.setChoiceReturnCodesToEncodedVotingOptions(choiceReturnCodesToEncodedVotingOptions)
							.build();
				}).toList();

		return new VoterReturnCodesPayload.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVoterReturnCodes(voterReturnCodes)
				.build();
	}

	private LongVoteCastReturnCodesAllowListPayload generateLongVoteCastReturnCodesAllowListPayload(
			final ReturnCodesGenerationOutput returnCodesGenerationOutput) {

		final String electionEventId = returnCodesGenerationOutput.getElectionEventId();
		final String verificationCardSetId = returnCodesGenerationOutput.getVerificationCardSetId();
		final List<String> longVoteCastReturnCodesAllowList = returnCodesGenerationOutput.getLongVoteCastReturnCodesAllowList();

		final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload =
				new LongVoteCastReturnCodesAllowListPayload(electionEventId, verificationCardSetId, longVoteCastReturnCodesAllowList);
		final Hashable additionalContextData = ChannelSecurityContextData.longVoteCastReturnCodesAllowList(electionEventId, verificationCardSetId);
		try {
			final byte[] signature = signatureKeystoreService.generateSignature(longVoteCastReturnCodesAllowListPayload, additionalContextData);
			longVoteCastReturnCodesAllowListPayload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format(
					"Failed to sign long vote cast return codes allow list payload. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}

		LOGGER.debug("Successfully signed long vote cast return codes allow list payload. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);

		return longVoteCastReturnCodesAllowListPayload;
	}

	private CryptoPrimitivesPayloadSignature signPayload(final ReturnCodesMappingTablePayload payload, final String electionEventId,
			final String verificationCardSetId) {
		final Hashable additionalContextData = ChannelSecurityContextData.cmTable(electionEventId, verificationCardSetId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload, additionalContextData);

			return new CryptoPrimitivesPayloadSignature(signature, null);

		} catch (final SignatureException se) {
			final String message = String.format(
					"Failed to sign the return codes mapping table payload [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId);
			throw new IllegalStateException(message, se);
		}
	}

	private Ballot getBallot(final String electionEventId, final String votingCardSetId) {

		final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);
		checkState(isNotBlank(ballotBoxId), "No ballot box found for voting card set. [votingCardSetId: %s]", votingCardSetId);

		final String ballotId = ballotBoxRepository.getBallotId(ballotBoxId);
		checkState(isNotBlank(ballotId), "No ballot found for ballot box. [ballotBoxId: %s]", ballotBoxId);

		return ballotService.getBallot(electionEventId, ballotId);
	}

}
