/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.votingserver.orchestrator.OrchestratorFacade;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.IdentifierValidationService;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.VerificationCardState;
import ch.post.it.evoting.votingserver.processor.voting.AuthenticationChallenge;
import ch.post.it.evoting.votingserver.processor.voting.AuthenticationStep;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTable;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTableSupplier;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeService;

/**
 * Generate the short Vote Cast Return Code based on the confirmation message - in interaction with the control components.
 */
@Service
public class VoteCastReturnCodeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VoteCastReturnCodeService.class);

	private final OrchestratorFacade orchestratorFacade;
	private final ExtractVCCAlgorithm extractVCCAlgorithm;
	private final ElectionEventService electionEventService;
	private final VerificationCardService verificationCardService;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final IdentifierValidationService identifierValidationService;
	private final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier;
	private final VerifyAuthenticationChallengeService verifyAuthenticationChallengeService;

	public VoteCastReturnCodeService(
			final OrchestratorFacade orchestratorFacade,
			final ExtractVCCAlgorithm extractVCCAlgorithm,
			final ElectionEventService electionEventService,
			final VerificationCardService verificationCardService,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final IdentifierValidationService identifierValidationService,
			final ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier,
			final VerifyAuthenticationChallengeService verifyAuthenticationChallengeService) {
		this.extractVCCAlgorithm = extractVCCAlgorithm;
		this.electionEventService = electionEventService;
		this.verificationCardService = verificationCardService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.orchestratorFacade = orchestratorFacade;
		this.identifierValidationService = identifierValidationService;
		this.returnCodesMappingTableSupplier = returnCodesMappingTableSupplier;
		this.verifyAuthenticationChallengeService = verifyAuthenticationChallengeService;
	}

	/**
	 * Calculates in interaction with the control components the short Vote Cast Return Code based on the confirmation message received by the voting
	 * client.
	 *
	 * @param contextIds              the context ids.
	 * @param confirmationKey         the confirmation key.
	 * @param authenticationChallenge the {@link AuthenticationChallenge} containing the credential id and derived authentication challenge.
	 * @return The short Vote Cast Return Code.
	 * @throws NullPointerException if any parameter is null.
	 */
	@SuppressWarnings("java:S117")
	public String retrieveShortVoteCastCode(final ContextIds contextIds, final GqElement confirmationKey,
			final AuthenticationChallenge authenticationChallenge) {

		checkNotNull(contextIds);
		checkNotNull(confirmationKey);
		checkNotNull(authenticationChallenge);

		final String credentialId = authenticationChallenge.derivedVoterIdentifier();
		identifierValidationService.validateContextIds(contextIds, credentialId);
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		checkArgument(encryptionGroup.equals(confirmationKey.getGroup()),
				"The encryption group does not match the confirmation key's group. [contextIds: %s]", contextIds);

		// Verify authentication challenge.
		verifyAuthenticationChallengeService.verifyAuthenticationChallenge(electionEventId, AuthenticationStep.CONFIRM_VOTE, authenticationChallenge);

		LOGGER.debug("Generating the short Vote Cast Return Code... [contextIds: {}]", contextIds);

		// Create VotingServerConfirmPayload to send.
		final VotingServerConfirmPayload votingServerConfirmPayload = createVotingServerConfirmPayload(contextIds, confirmationKey);

		// Ask the control components to compute the long vote cast return code shares lCC_j_id.
		final List<LongVoteCastReturnCodesShare> longVoteCastReturnCodesShares = collectLongVoteCastReturnCodeShares(contextIds,
				votingServerConfirmPayload);

		// Retrieve short codes by combining CCR shares and looking up the Return Codes Mapping Table.
		final ExtractVCCContext extractVCCContext = new ExtractVCCContext(votingServerConfirmPayload.getEncryptionGroup(), electionEventId);

		final GroupVector<GqElement, GqGroup> lVCCShares = longVoteCastReturnCodesShares.stream()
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

		return shortVoteCastReturnCode;
	}

	private VotingServerConfirmPayload createVotingServerConfirmPayload(final ContextIds contextIds, final GqElement confirmationKeyElement) {
		final GqGroup encryptionGroup = confirmationKeyElement.getGroup();
		final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, confirmationKeyElement);

		// Create and sign payload.
		final VotingServerConfirmPayload votingServerConfirmPayload = new VotingServerConfirmPayload(encryptionGroup, confirmationKey);
		final CryptoPrimitivesSignature signature = generateSignature(votingServerConfirmPayload, contextIds);
		votingServerConfirmPayload.setSignature(signature);
		LOGGER.info("Successfully signed the voting server confirm payload. [contextIds: {}]", contextIds);

		return votingServerConfirmPayload;
	}

	private CryptoPrimitivesSignature generateSignature(final VotingServerConfirmPayload votingServerConfirmPayload, final ContextIds contextIds) {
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

	private List<LongVoteCastReturnCodesShare> collectLongVoteCastReturnCodeShares(final ContextIds contextIds,
			final VotingServerConfirmPayload votingServerConfirmPayload) {

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final List<ControlComponentlVCCSharePayload> longReturnCodesSharePayloads = orchestratorFacade.getLongVoteCastReturnCodesContributions(
				electionEventId, verificationCardSetId, verificationCardId, votingServerConfirmPayload);

		// Vote Cast Return Code computation response correctly received.
		LOGGER.info("Successfully retrieved the Long Vote Cast Return Code shares. [contextIds: {}]", contextIds);

		verifyPayloadSignatures(contextIds, longReturnCodesSharePayloads);
		LOGGER.info("Successfully verified the Long Vote Cast Return Code shares. [contextIds: {}]", contextIds);

		return longReturnCodesSharePayloads.stream()
				.map(ControlComponentlVCCSharePayload::getLongVoteCastReturnCodesShare)
				.map(o -> o.orElseThrow(() -> new IllegalStateException("We should not reach this state.")))
				.toList();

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

}
