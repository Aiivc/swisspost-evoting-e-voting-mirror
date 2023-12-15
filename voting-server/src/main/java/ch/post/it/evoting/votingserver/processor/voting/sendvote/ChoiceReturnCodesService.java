/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;
import java.util.Comparator;
import java.util.List;

import org.bouncycastle.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.commandmessaging.Command;
import ch.post.it.evoting.commandmessaging.CommandService;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ContextIdExtractor;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.sendvote.CombinedControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentLCCSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.LongChoiceReturnCodesShare;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.votingserver.orchestrator.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.orchestrator.messaging.ResponseCompletionService;
import ch.post.it.evoting.votingserver.orchestrator.messaging.Serializer;
import ch.post.it.evoting.votingserver.orchestrator.shelf.WorkflowShelfService;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.VerificationCardState;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTable;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTableSupplier;

/**
 * Generate the short Choice Return Codes based on the encrypted partial choice return codes - in interaction with the control components.
 */
@Service
public class ChoiceReturnCodesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ChoiceReturnCodesService.class);

	private final ExtractCRCAlgorithm extractCRCAlgorithm;
	private final ElectionEventService electionEventService;
	private final VerificationCardService verificationCardService;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;
	private final ResponseCompletionService responseCompletionService;
	private final MessageHandler messageHandler;
	private final CommandService commandService;
	private final Serializer serializer;
	private final WorkflowShelfService workflowShelfService;

	ChoiceReturnCodesService(
			final ExtractCRCAlgorithm extractCRCAlgorithm,
			final ElectionEventService electionEventService,
			final VerificationCardService verificationCardService,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms,
			final ResponseCompletionService responseCompletionService,
			final MessageHandler messageHandler,
			final CommandService commandService,
			final Serializer serializer,
			final WorkflowShelfService workflowShelfService) {
		this.extractCRCAlgorithm = extractCRCAlgorithm;
		this.electionEventService = electionEventService;
		this.verificationCardService = verificationCardService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.returnCodesMappingTableSupplier = returnCodesMappingTableSupplier;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
		this.responseCompletionService = responseCompletionService;
		this.messageHandler = messageHandler;
		this.commandService = commandService;
		this.serializer = serializer;
		this.workflowShelfService = workflowShelfService;
	}

	@Transactional
	public String retrieveShortChoiceReturnCodes(final ContextIds contextIds, final String credentialId,
			final EncryptedVerifiableVote encryptedVerifiableVote) {
		checkNotNull(contextIds);
		validateUUID(credentialId);
		checkNotNull(encryptedVerifiableVote);

		final String electionEventId = contextIds.electionEventId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		checkArgument(encryptionGroup.equals(encryptedVerifiableVote.encryptedVote().getGroup()),
				"The encryption group does not match the encrypted verifiable vote's group. [contextIds: %s]", contextIds);

		LOGGER.debug("Requesting Long Choice Return Codes to the control components... [contextIds: {}]", contextIds);

		// Ask the control components to partially decrypt the pCC.
		// Create and sign VotingServerEncryptedVotePayload with secret signing key.
		final VotingServerEncryptedVotePayload votingServerEncryptedVotePayload = new VotingServerEncryptedVotePayload(encryptionGroup,
				encryptedVerifiableVote);

		final CryptoPrimitivesSignature signature = getPayloadSignature(contextIds, votingServerEncryptedVotePayload);
		votingServerEncryptedVotePayload.setSignature(signature);

		final String correlationId = messageHandler.generateCorrelationId();
		final ContextShelf contextShelf = new ContextShelf(correlationId, contextIds, encryptionGroup);
		workflowShelfService.pushToShelf(correlationId, contextShelf);

		messageHandler.sendMessage(votingServerEncryptedVotePayload, correlationId);

		return correlationId;
	}

	@Transactional
	public void onPartiallyDecryptPccResponse(final String correlationId,
			final ControlComponentPartialDecryptPayload lastControlComponentPartialDecryptPayload) {
		checkNotNull(correlationId);
		checkNotNull(lastControlComponentPartialDecryptPayload);

		final ContextShelf contextShelf = workflowShelfService.pullFromShelf(correlationId, ContextShelf.class);
		final ContextIds contextIds = contextShelf.contextIds();

		List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads = commandService.findAllCommandsWithCorrelationId(
						correlationId).stream()
				.map(Command::getResponsePayload)
				.map(bytes -> serializer.deserialize(bytes, ControlComponentPartialDecryptPayload.class))
				.sorted(Comparator.comparingInt(
						controlComponentPartialDecryptPayload -> controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().nodeId()))
				.toList();

		LOGGER.info("Partial decryptions received from the control-components. [contextIds: {}]", contextIds);

		verifyPCCPayloads(controlComponentPartialDecryptPayloads);

		// Combine response payloads.
		final CombinedControlComponentPartialDecryptPayload combinedPCCPayloads = new CombinedControlComponentPartialDecryptPayload(
				controlComponentPartialDecryptPayloads);

		final String newCorrelationId = messageHandler.generateCorrelationId();
		workflowShelfService.pushToShelf(newCorrelationId, contextShelf);

		// Ask the control components to compute the Long Choice Return Codes shares. The DecryptPCC_j will be done at same time by the CCs.
		messageHandler.sendMessage(combinedPCCPayloads, newCorrelationId);
	}

	@Transactional
	public void onLongChoiceReturnCodesSharesResponse(final String correlationId,
			final ControlComponentLCCSharePayload lastControlComponentLCCSharePayload) {
		checkNotNull(correlationId);
		checkNotNull(lastControlComponentLCCSharePayload);

		final ContextShelf contextShelf = workflowShelfService.pullFromShelf(correlationId, ContextShelf.class);
		final String rootCorrelationId = contextShelf.rootCorrelationId();
		final ContextIds contextIds = contextShelf.contextIds();
		final GqGroup encryptionGroup = contextShelf.encryptionGroup();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardId = contextIds.verificationCardId();
		final String verificationCardSetId = contextIds.verificationCardSetId();

		List<ControlComponentLCCSharePayload> controlComponentLCCSharePayloads = commandService.findAllCommandsWithCorrelationId(correlationId)
				.stream()
				.map(Command::getResponsePayload)
				.map(bytes -> serializer.deserialize(bytes, ControlComponentLCCSharePayload.class))
				.toList();

		LOGGER.info("Retrieved the long Choice Return Code shares payloads. [contextIds: {}]", contextIds);

		verifySharesPayloadSignatures(contextIds, controlComponentLCCSharePayloads);

		// Retrieve short Choice Return Codes by combining CCR shares and looking up the Return Codes Mapping Table.
		final PrimesMappingTable primesMappingTable = verificationCardService.getPrimesMappingTable(verificationCardId);
		final List<String> blankCorrectnessInformation = primesMappingTableAlgorithms.getBlankCorrectnessInformation(primesMappingTable);
		final ExtractCRCContext extractCRCContext = new ExtractCRCContext(encryptionGroup, electionEventId, blankCorrectnessInformation);

		final List<GroupVector<GqElement, GqGroup>> lCCShares = getLCCShares(controlComponentLCCSharePayloads);
		final ReturnCodesMappingTable returnCodesMappingTable = returnCodesMappingTableSupplier.get(verificationCardSetId);
		final ExtractCRCInput extractCRCInput = new ExtractCRCInput(lCCShares, verificationCardId, returnCodesMappingTable);

		final ExtractCRCOutput shortChoiceReturnCodesOutput = extractCRCAlgorithm.extractCRC(extractCRCContext, extractCRCInput);
		LOGGER.info("Successfully retrieved short Choice Return Codes. [contextIds: {}]", contextIds);

		// Save the short Choice Return Codes for later use in case of a re-login and transition to SENT.
		final List<String> shortChoiceReturnCodes = shortChoiceReturnCodesOutput.getShortChoiceReturnCodes();
		verificationCardService.saveSentState(verificationCardId, shortChoiceReturnCodes);
		LOGGER.info("Successfully saved state. [contextIds: {}, state: {}]", contextIds, VerificationCardState.SENT);

		responseCompletionService.notifyResponseCompleted(rootCorrelationId, shortChoiceReturnCodes);
	}

	private CryptoPrimitivesSignature getPayloadSignature(final ContextIds contextIds, final VotingServerEncryptedVotePayload payload) {
		final Hashable additionalContextData = ChannelSecurityContextData.votingServerEncryptedVote(contextIds.electionEventId(),
				contextIds.verificationCardSetId(), contextIds.verificationCardId());
		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload, additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not generate voting server encrypted vote payload signature. [contextIds: %s]", contextIds));
		}
	}

	public List<String> waitForResponse(final String correlationId) {
		return responseCompletionService.registerForResponseCompletion(correlationId, new TypeReference<List<String>>() {
		}).get();
	}

	private void verifyPCCPayloads(final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads) {
		final boolean isGqGroupEquals = controlComponentPartialDecryptPayloads.stream()
				.map(ControlComponentPartialDecryptPayload::getEncryptionGroup)
				.distinct()
				.count() == 1;

		if (!isGqGroupEquals) {
			throw new IllegalStateException("GqGroup is not identical for all the payloads.");
		}

		final boolean isContextIdsEquals = controlComponentPartialDecryptPayloads.stream()
				.map(ControlComponentPartialDecryptPayload::getPartiallyDecryptedEncryptedPCC)
				.map(PartiallyDecryptedEncryptedPCC::contextIds)
				.distinct()
				.count() == 1;

		if (!isContextIdsEquals) {
			throw new IllegalStateException("ContextIds are not identical for all the payloads.");
		}
	}

	/**
	 * Extracts the lCC shares from the contributions.
	 */
	@VisibleForTesting
	List<GroupVector<GqElement, GqGroup>> getLCCShares(final List<ControlComponentLCCSharePayload> longReturnCodesSharePayloads) {
		return longReturnCodesSharePayloads.stream()
				.map(ControlComponentLCCSharePayload::getLongChoiceReturnCodesShare)
				.map(LongChoiceReturnCodesShare::longChoiceReturnCodeShare)
				.toList();
	}

	/**
	 * Verifies the signatures of the received {@link ControlComponentLCCSharePayload}s.
	 */
	private void verifySharesPayloadSignatures(final ContextIds contextIds,
			final List<ControlComponentLCCSharePayload> controlComponentLCCSharePayloads) {
		for (final ControlComponentLCCSharePayload payload : controlComponentLCCSharePayloads) {
			final int nodeId = payload.getLongChoiceReturnCodesShare().nodeId();
			final Hashable additionalContextData = ChannelSecurityContextData.controlComponentLCCShare(nodeId, contextIds.electionEventId(),
					contextIds.verificationCardSetId(), contextIds.verificationCardId());

			final CryptoPrimitivesSignature signature = payload.getSignature();

			checkState(signature != null, "The signature of the long return codes share payload is null. [nodeId: %s, contextIds: %s]",
					nodeId, contextIds);

			final boolean isSignatureValid;
			try {
				isSignatureValid = signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(nodeId), payload, additionalContextData,
						signature.signatureContents());
			} catch (final SignatureException e) {
				throw new IllegalStateException(
						String.format("Could not verify the signature of the long return codes share payload. [nodeId: %s, contextIds: %s]",
								nodeId, contextIds));
			}

			if (!isSignatureValid) {
				throw new InvalidPayloadSignatureException(ControlComponentLCCSharePayload.class,
						String.format("[nodeId: %s, contextIds: %s]", nodeId, contextIds));
			}
		}
	}

	public MessageHandler.ResponseMessageData getMessageData(final ControlComponentPartialDecryptPayload controlComponentPartialDecryptPayload) {
		checkNotNull(controlComponentPartialDecryptPayload);

		final String electionEventId = controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().contextIds().electionEventId();
		final int nodeId = controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().nodeId();

		return new MessageHandler.ResponseMessageData(electionEventId, nodeId, ContextIdExtractor.extract(controlComponentPartialDecryptPayload));
	}

	public ControlComponentPartialDecryptPayload deserializePartialDecryptPayload(byte[] bytes) {
		checkNotNull(bytes);

		final byte[] bytesCopy = Arrays.copyOf(bytes, bytes.length);

		return serializer.deserialize(bytesCopy, ControlComponentPartialDecryptPayload.class);
	}

	public MessageHandler.ResponseMessageData getMessageData(final ControlComponentLCCSharePayload controlComponentLCCSharePayload) {
		checkNotNull(controlComponentLCCSharePayload);

		final String electionEventId = controlComponentLCCSharePayload.getLongChoiceReturnCodesShare().electionEventId();
		final int nodeId = controlComponentLCCSharePayload.getLongChoiceReturnCodesShare().nodeId();

		return new MessageHandler.ResponseMessageData(electionEventId, nodeId, ContextIdExtractor.extract(controlComponentLCCSharePayload));
	}

	public ControlComponentLCCSharePayload deserializeLCCSharePayload(byte[] bytes) {
		checkNotNull(bytes);
		final byte[] bytesCopy = Arrays.copyOf(bytes, bytes.length);

		return serializer.deserialize(bytesCopy, ControlComponentLCCSharePayload.class);
	}

	private record ContextShelf(String rootCorrelationId, ContextIds contextIds, GqGroup encryptionGroup) {
		public ContextShelf {
			checkNotNull(rootCorrelationId);
			checkNotNull(contextIds);
			checkNotNull(encryptionGroup);
		}
	}

}
