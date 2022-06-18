/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;
import java.security.SignatureException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.PrimesMappingTableEntry;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.domain.configuration.SetupComponentTallyDataPayload;
import ch.post.it.evoting.domain.configuration.VoterReturnCodes;
import ch.post.it.evoting.domain.configuration.VoterReturnCodesPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.SetupComponentLVCCAllowListPayload;
import ch.post.it.evoting.securedatamanager.SetupComponentTallyDataPayloadService;
import ch.post.it.evoting.securedatamanager.task.ExecutionTaskService;
import ch.post.it.evoting.securedatamanager.task.ExecutionTaskType;

@Service
@ConditionalOnProperty("role.isConfig")
public class ReturnCodesPayloadsGeneratedService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesPayloadsGeneratedService.class);

	private final ExecutionTaskService executionTaskService;
	private final VotingCardSetDataGenerationService votingCardSetDataGenerationService;
	private final ReturnCodesPayloadsPersistenceService returnCodesPayloadsPersistenceService;
	private final ApplicationEventPublisher applicationEventPublisher;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadService;

	public ReturnCodesPayloadsGeneratedService(
			final ExecutionTaskService executionTaskService,
			final VotingCardSetDataGenerationService votingCardSetDataGenerationService,
			final ReturnCodesPayloadsPersistenceService returnCodesPayloadsPersistenceService,
			final ApplicationEventPublisher applicationEventPublisher,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystore<Alias> signatureKeystoreService,
			final SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadService) {
		this.executionTaskService = executionTaskService;
		this.votingCardSetDataGenerationService = votingCardSetDataGenerationService;
		this.returnCodesPayloadsPersistenceService = returnCodesPayloadsPersistenceService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.applicationEventPublisher = applicationEventPublisher;
		this.setupComponentTallyDataPayloadService = setupComponentTallyDataPayloadService;
	}

	/**
	 * Generates and persists on the file system the following payloads:
	 * <ul>
	 *     <li>Setup component CMTable payload</li>
	 *     <li>Voter Return Codes payload</li>
	 *     <li>Setup component LVCC allow list payload</li>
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

		// Setup component CMTable payload
		final SetupComponentCMTablePayload setupComponentCMTablePayload = new SetupComponentCMTablePayload.Builder()
				.setElectionEventId(returnCodesGenerationOutput.getElectionEventId())
				.setVerificationCardSetId(returnCodesGenerationOutput.getVerificationCardSetId())
				.setReturnCodesMappingTable(returnCodesGenerationOutput.getReturnCodesMappingTable())
				.build();

		final CryptoPrimitivesSignature signature =
				signPayload(setupComponentCMTablePayload, electionEventId, returnCodesGenerationOutput.getVerificationCardSetId());

		setupComponentCMTablePayload.setSignature(signature);

		LOGGER.debug("Successfully signed setup component CMTable payload [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, returnCodesGenerationOutput.getVerificationCardSetId());

		// Voter Return Codes payload
		final VoterReturnCodesPayload voterReturnCodesPayload = generateVoterReturnCodesPayload(returnCodesGenerationOutput);

		// Setup component LVCC allow list payload
		final SetupComponentLVCCAllowListPayload setupComponentLVCCAllowListPayload =
				generateLongVoteCastReturnCodesAllowListPayload(returnCodesGenerationOutput);

		// Persist the payloads
		returnCodesPayloadsPersistenceService.save(returnCodesGenerationOutput.getElectionEventId(), votingCardSetId, setupComponentCMTablePayload,
				voterReturnCodesPayload, setupComponentLVCCAllowListPayload);

		LOGGER.info("Return codes payloads are successfully generated and persisted. [electionEventId: {}, votingCardSetId: {}]",
				returnCodesGenerationOutput.getElectionEventId(), votingCardSetId);

		final VotingCardSetGenerationStatusEvent votingCardSetGenerationStatusEvent = new VotingCardSetGenerationStatusEvent.Builder()
				.setElectionEventId(electionEventId)
				.setVotingCardSetId(votingCardSetId)
				.setGenerationType(GenerationType.EXECUTION_TASK).build();
		applicationEventPublisher.publishEvent(votingCardSetGenerationStatusEvent);
		LOGGER.debug("ExecutionTask generation event is published. [votingCardSetId: {}]", votingCardSetId);
	}

	private VoterReturnCodesPayload generateVoterReturnCodesPayload(final ReturnCodesGenerationOutput returnCodesGenerationOutput) {
		final String electionEventId = returnCodesGenerationOutput.getElectionEventId();
		final String verificationCardSetId = returnCodesGenerationOutput.getVerificationCardSetId();
		final List<BigInteger> encodedVotingOptions = loadSetupComponentTallyDataPayload(electionEventId, verificationCardSetId)
				.getPrimesMappingTable()
				.getPTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.map(GqElement::getValue)
				.toList();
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

	private SetupComponentLVCCAllowListPayload generateLongVoteCastReturnCodesAllowListPayload(
			final ReturnCodesGenerationOutput returnCodesGenerationOutput) {

		final String electionEventId = returnCodesGenerationOutput.getElectionEventId();
		final String verificationCardSetId = returnCodesGenerationOutput.getVerificationCardSetId();
		final List<String> longVoteCastReturnCodesAllowList = returnCodesGenerationOutput.getLongVoteCastReturnCodesAllowList();

		final SetupComponentLVCCAllowListPayload setupComponentLVCCAllowListPayload =
				new SetupComponentLVCCAllowListPayload(electionEventId, verificationCardSetId, longVoteCastReturnCodesAllowList);
		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, verificationCardSetId);
		try {
			final byte[] signature = signatureKeystoreService.generateSignature(setupComponentLVCCAllowListPayload, additionalContextData);
			setupComponentLVCCAllowListPayload.setSignature(new CryptoPrimitivesSignature(signature));
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format(
					"Failed to sign setup component LVCC allow list payload. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}

		LOGGER.debug("Successfully signed setup component LVCC allow list payload. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);

		return setupComponentLVCCAllowListPayload;
	}

	private CryptoPrimitivesSignature signPayload(final SetupComponentCMTablePayload payload, final String electionEventId,
			final String verificationCardSetId) {
		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentCMTable(electionEventId, verificationCardSetId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload, additionalContextData);

			return new CryptoPrimitivesSignature(signature);

		} catch (final SignatureException se) {
			final String message = String.format(
					"Failed to sign the setup component CMTable payload [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId);
			throw new IllegalStateException(message, se);
		}
	}

	private SetupComponentTallyDataPayload loadSetupComponentTallyDataPayload(final String electionEventId, final String verificationCardSetId) {
		final SetupComponentTallyDataPayload setupComponentTallyDataPayload =
				setupComponentTallyDataPayloadService.load(electionEventId, verificationCardSetId);

		final CryptoPrimitivesSignature signature = setupComponentTallyDataPayload.getSignature();

		checkState(signature != null,
				"The signature of the setup component tally data payload is null. [electionEventId: %s, verificationCardSetId: %s]",
				electionEventId, verificationCardSetId);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentTallyData(electionEventId, verificationCardSetId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, setupComponentTallyDataPayload,
					additionalContextData, setupComponentTallyDataPayload.getSignature().signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format(
							"Could not verify the signature of the setup component tally data payload. [electionEventId: %s, verificationCardSetId: %s]",
							electionEventId, verificationCardSetId));
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(SetupComponentTallyDataPayload.class,
					String.format("[electionEventId: %s, verificationCardSetId: %s]", electionEventId, verificationCardSetId));
		}

		return setupComponentTallyDataPayload;
	}

}
