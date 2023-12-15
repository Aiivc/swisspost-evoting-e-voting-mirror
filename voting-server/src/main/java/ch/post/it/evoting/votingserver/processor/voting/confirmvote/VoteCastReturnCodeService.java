/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static ch.post.it.evoting.votingserver.common.Constants.MAX_CONFIRMATION_ATTEMPTS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.commandmessaging.Command;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ContextIdExtractor;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCRequestPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.votingserver.common.ConfirmationKeyInvalidException;
import ch.post.it.evoting.votingserver.orchestrator.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.orchestrator.messaging.ResponseCompletionService;
import ch.post.it.evoting.votingserver.orchestrator.messaging.Serializer;
import ch.post.it.evoting.votingserver.orchestrator.shelf.WorkflowShelfService;
import ch.post.it.evoting.votingserver.orchestrator.voting.CommandFacade;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.VerificationCardState;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTable;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTableSupplier;

/**
 * Generate the short Vote Cast Return Code based on the confirmation message - in interaction with the control components.
 */
@Service
public class VoteCastReturnCodeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VoteCastReturnCodeService.class);

	private final ExtractVCCAlgorithm extractVCCAlgorithm;
	private final ElectionEventService electionEventService;
	private final VerificationCardService verificationCardService;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier;
	private final MessageHandler messageHandler;
	private final CommandFacade commandFacade;
	private final Serializer serializer;
	private final WorkflowShelfService workflowShelfService;
	private final ResponseCompletionService responseCompletionService;

	public VoteCastReturnCodeService(
			final ExtractVCCAlgorithm extractVCCAlgorithm,
			final ElectionEventService electionEventService,
			final VerificationCardService verificationCardService,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier,
			final MessageHandler messageHandler,
			final CommandFacade commandFacade,
			final Serializer serializer,
			final WorkflowShelfService workflowShelfService,
			final ResponseCompletionService responseCompletionService) {
		this.extractVCCAlgorithm = extractVCCAlgorithm;
		this.electionEventService = electionEventService;
		this.verificationCardService = verificationCardService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.returnCodesMappingTableSupplier = returnCodesMappingTableSupplier;
		this.messageHandler = messageHandler;
		this.commandFacade = commandFacade;
		this.serializer = serializer;
		this.workflowShelfService = workflowShelfService;
		this.responseCompletionService = responseCompletionService;
	}

	/**
	 * Calculates in interaction with the control components the short Vote Cast Return Code based on the confirmation message received by the voting
	 * client.
	 *
	 * @param contextIds      the context ids.
	 * @param confirmationKey the confirmation key.
	 * @return The short Vote Cast Return Code.
	 * @throws NullPointerException if any parameter is null.
	 */
	@SuppressWarnings("java:S117")
	@Transactional
	public String retrieveShortVoteCastCode(final ContextIds contextIds, final GqElement confirmationKey) {
		checkNotNull(contextIds);
		checkNotNull(confirmationKey);

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardId = contextIds.verificationCardId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		checkArgument(encryptionGroup.equals(confirmationKey.getGroup()),
				"The encryption group does not match the confirmation key's group. [contextIds: %s]", contextIds);

		LOGGER.debug("Generating the short Vote Cast Return Code... [contextIds: {}]", contextIds);

		// Transition to CONFIRMING.
		verificationCardService.saveConfirmingState(verificationCardId);
		LOGGER.info("Successfully saved state. [contextIds: {}, state: {}]", contextIds, VerificationCardState.CONFIRMING);

		// Create VotingServerConfirmPayload to send.
		final VotingServerConfirmPayload votingServerConfirmPayload = createVotingServerConfirmPayload(contextIds, confirmationKey);

		final String correlationId = messageHandler.generateCorrelationId();

		final ShelfElement shelfElement = new ShelfElement(correlationId, contextIds, encryptionGroup);
		workflowShelfService.pushToShelf(correlationId, shelfElement);

		// Ask the control components to compute the long vote cast return code shares lCC_j_id.
		messageHandler.sendMessage(votingServerConfirmPayload, correlationId);

		return correlationId;
	}

	@Transactional
	public void onControlComponenthlVCCPayload(final String correlationId, final ControlComponenthlVCCPayload lastControlComponenthlVCCPayload) {
		checkNotNull(correlationId);
		checkNotNull(lastControlComponenthlVCCPayload);

		final ShelfElement shelfElement = workflowShelfService.pullFromShelf(correlationId, ShelfElement.class);
		final ContextIds contextIds = shelfElement.contextIds();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final List<ControlComponenthlVCCPayload> controlComponenthlVCCPayloads = commandFacade.getAllNodesResponses(correlationId).stream()
				.map(Command::getResponsePayload)
				.map(this::deserializeControlComponenthlVCCPayload)
				.sorted(Comparator.comparingInt(ControlComponenthlVCCPayload::getNodeId))
				.toList();

		LOGGER.info("Received Long Vote Cast Return Codes Share hashes [electionEventId : {}, verificationCardSetId : {}, verificationCardId : {}]",
				electionEventId, verificationCardSetId, verificationCardId);

		final String newCorrelationId = messageHandler.generateCorrelationId();
		workflowShelfService.pushToShelf(newCorrelationId, shelfElement);

		final ControlComponenthlVCCRequestPayload controlComponenthlVCCRequestPayload = new ControlComponenthlVCCRequestPayload(
				controlComponenthlVCCPayloads);

		messageHandler.sendMessage(controlComponenthlVCCRequestPayload, newCorrelationId);
	}

	@Transactional
	public void onControlComponentlVCCSharePayloadResponse(final String correlationId,
			final ControlComponentlVCCSharePayload lastControlComponentlVCCSharePayload) {
		checkNotNull(correlationId);
		checkNotNull(lastControlComponentlVCCSharePayload);

		final ShelfElement shelfElement = workflowShelfService.pullFromShelf(correlationId, ShelfElement.class);
		final String rootCorrelationId = shelfElement.rootCorrelationId();
		final ContextIds contextIds = shelfElement.contextIds();
		final GqGroup encryptionGroup = shelfElement.encryptionGroup();

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final List<ControlComponentlVCCSharePayload> controlComponentlVCCSharePayloads = commandFacade.getAllNodesResponses(correlationId).stream()
				.map(Command::getResponsePayload)
				.map(this::deserializeControlComponentLVCCSharePayload)
				.sorted(Comparator.comparingInt(ControlComponentlVCCSharePayload::getNodeId))
				.toList();

		// Vote Cast Return Code computation response correctly received.
		LOGGER.info("Successfully retrieved the Long Vote Cast Return Code shares. [contextIds: {}]", contextIds);

		verifyPayloadSignatures(contextIds, controlComponentlVCCSharePayloads);

		LOGGER.info("Successfully verified the Long Vote Cast Return Code shares. [contextIds: {}]", contextIds);

		if (!controlComponentlVCCSharePayloads.stream().allMatch(ControlComponentlVCCSharePayload::isVerified)) {
			final int confirmationAttempt = verificationCardService.incrementConfirmationAttempts(verificationCardId);
			final int remainingAttempts = MAX_CONFIRMATION_ATTEMPTS - confirmationAttempt;

			final String message = String.format("The ControlComponentlVCCSharePayload are not all verified. [contextIds: %s]", contextIds);
			final ConfirmationKeyInvalidException exception = new ConfirmationKeyInvalidException(message, remainingAttempts);
			LOGGER.info(message, exception);

			responseCompletionService.notifyException(rootCorrelationId, exception);
		} else {
			final ExtractVCCContext extractVCCContext = new ExtractVCCContext(encryptionGroup, electionEventId);

			// Retrieve short codes by combining CCR shares and looking up the CMTable.
			final GroupVector<GqElement, GqGroup> lVCCShares = controlComponentlVCCSharePayloads.stream()
					.map(ControlComponentlVCCSharePayload::getLongVoteCastReturnCodesShare)
					.map(o -> o.orElseThrow(() -> new IllegalStateException("We should not reach this state.")))
					.map(LongVoteCastReturnCodesShare::longVoteCastReturnCodeShare)
					.collect(GroupVector.toGroupVector());
			final ReturnCodesMappingTable returnCodesMappingTable = returnCodesMappingTableSupplier.get(verificationCardSetId);
			final ExtractVCCInput extractVCCInput = new ExtractVCCInput(lVCCShares, verificationCardId, returnCodesMappingTable);

			final ExtractVCCOutput voteCastReturnCodeOutput = extractVCCAlgorithm.extractVCC(extractVCCContext, extractVCCInput);
			LOGGER.info("Short Vote Cast Return Code successfully retrieved. [contextIds: {}]", contextIds);

			// Save the short Vote Cast Return Code for later use in case of a re-login and transition to CONFIRMED.
			final String shortVoteCastReturnCode = voteCastReturnCodeOutput.shortVoteCastReturnCode();
			verificationCardService.saveConfirmedState(verificationCardId, shortVoteCastReturnCode);
			LOGGER.info("Successfully saved state. [contextIds: {}, state: {}]", contextIds, VerificationCardState.CONFIRMED);

			responseCompletionService.notifyResponseCompleted(rootCorrelationId, shortVoteCastReturnCode);
		}
	}

	public String waitForResponse(final String correlationId) {
		return responseCompletionService.registerForResponseCompletion(correlationId, String.class).get();
	}

	public ControlComponentlVCCSharePayload deserializeControlComponentLVCCSharePayload(final byte[] bytes) {
		checkNotNull(bytes);
		final byte[] bytesCopy = Arrays.copyOf(bytes, bytes.length);
		return serializer.deserialize(bytesCopy, ControlComponentlVCCSharePayload.class);
	}

	public ControlComponenthlVCCPayload deserializeControlComponenthlVCCPayload(final byte[] bytes) {
		checkNotNull(bytes);
		final byte[] bytesCopy = Arrays.copyOf(bytes, bytes.length);
		return serializer.deserialize(bytesCopy, ControlComponenthlVCCPayload.class);
	}

	private VotingServerConfirmPayload createVotingServerConfirmPayload(final ContextIds contextIds, final GqElement confirmationKeyElement) {
		final GqGroup encryptionGroup = confirmationKeyElement.getGroup();
		final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, confirmationKeyElement);

		// Create and sign payload.
		final VotingServerConfirmPayload votingServerConfirmPayload = new VotingServerConfirmPayload(encryptionGroup, confirmationKey);
		final CryptoPrimitivesSignature signature = getPayloadSignature(votingServerConfirmPayload, contextIds);
		votingServerConfirmPayload.setSignature(signature);
		LOGGER.info("Successfully signed the voting server confirm payload. [contextIds: {}]", contextIds);

		return votingServerConfirmPayload;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final VotingServerConfirmPayload votingServerConfirmPayload, final ContextIds contextIds) {
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final Hashable additionalContextData = ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId,
				verificationCardId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(votingServerConfirmPayload, additionalContextData);

			return new CryptoPrimitivesSignature(signature);

		} catch (final SignatureException se) {
			final String message = String.format("Failed to sign the voting server confirm payload. [contextIds: %s]", contextIds);
			throw new IllegalStateException(message, se);
		}
	}

	private void verifyPayloadSignatures(final ContextIds contextIds,
			final List<ControlComponentlVCCSharePayload> controlComponentlVCCSharePayloads) {

		for (final ControlComponentlVCCSharePayload payload : controlComponentlVCCSharePayloads) {
			final int nodeId = payload.getNodeId();
			final CryptoPrimitivesSignature signature = payload.getSignature();

			checkState(signature != null, "The signature of the Control Component lVCC Share payload is null. [nodeId: %s, contextIds: %s]",
					nodeId, contextIds);

			final Hashable additionalContextData = ChannelSecurityContextData.controlComponentlVCCShare(nodeId, contextIds.electionEventId(),
					contextIds.verificationCardSetId(), contextIds.verificationCardId());

			final boolean isSignatureValid;
			try {
				isSignatureValid = signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(nodeId), payload, additionalContextData,
						signature.signatureContents());
			} catch (final SignatureException e) {
				throw new IllegalStateException(
						String.format("Could not verify the signature of the Control Component lVCC Share payload. [nodeId: %s, contextIds: %s]",
								nodeId, contextIds));
			}
			if (!isSignatureValid) {
				throw new InvalidPayloadSignatureException(ControlComponentlVCCSharePayload.class,
						String.format("[nodeId: %s, contextIds: %s]", nodeId, contextIds));
			}
		}
	}

	public MessageHandler.ResponseMessageData extractMessageData(final ControlComponenthlVCCPayload controlComponenthlVCCPayload) {
		checkNotNull(controlComponenthlVCCPayload);
		final String electionEventId = controlComponenthlVCCPayload.getConfirmationKey().contextIds().electionEventId();
		final int nodeId = controlComponenthlVCCPayload.getNodeId();
		return new MessageHandler.ResponseMessageData(electionEventId, nodeId, ContextIdExtractor.extract(controlComponenthlVCCPayload));
	}

	public MessageHandler.ResponseMessageData extractMessageData(final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload) {
		checkNotNull(controlComponentlVCCSharePayload);
		final String electionEventId = controlComponentlVCCSharePayload.getElectionEventId();
		final int nodeId = controlComponentlVCCSharePayload.getNodeId();

		return new MessageHandler.ResponseMessageData(electionEventId, nodeId, ContextIdExtractor.extract(controlComponentlVCCSharePayload));
	}

	@VisibleForTesting
	record ShelfElement(String rootCorrelationId, ContextIds contextIds, GqGroup encryptionGroup) {
		public ShelfElement {
			checkNotNull(rootCorrelationId);
			checkNotNull(contextIds);
			checkNotNull(encryptionGroup);
		}
	}

}
