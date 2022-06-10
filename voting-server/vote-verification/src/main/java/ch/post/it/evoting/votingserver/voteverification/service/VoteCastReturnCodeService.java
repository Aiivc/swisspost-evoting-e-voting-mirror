/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.Base64;
import java.util.List;
import java.util.SortedMap;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.election.model.confirmation.TraceableConfirmationMessage;
import ch.post.it.evoting.domain.returncodes.ShortVoteCastReturnCodeAndComputeResults;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.verification.Verification;
import ch.post.it.evoting.votingserver.voteverification.domain.model.verification.VerificationRepository;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;
import ch.post.it.evoting.votingserver.voteverification.voting.confirmvote.ExtractVCCContext;
import ch.post.it.evoting.votingserver.voteverification.voting.confirmvote.ExtractVCCInput;
import ch.post.it.evoting.votingserver.voteverification.voting.confirmvote.ExtractVCCOutput;
import ch.post.it.evoting.votingserver.voteverification.voting.confirmvote.ExtractVCCService;

/**
 * Generate the short vote cast return code based on the confirmation message - in interaction with the control components.
 */
@Stateless
public class VoteCastReturnCodeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VoteCastReturnCodeService.class);

	private static final int REQUEST_ID_LENGTH = 32;

	private final ObjectMapper objectMapper;
	private final ExtractVCCService extractVCCService;
	private final VerificationRepository verificationRepository;
	private final ElectionEventService electionEventEncryptionParametersService;
	private final ReturnCodesMappingTableService returnCodesMappingTableService;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;
	private final Random random;

	@Inject
	public VoteCastReturnCodeService(
			final ObjectMapper objectMapper,
			final ExtractVCCService extractVCCService,
			final VerificationRepository verificationRepository,
			final ElectionEventService electionEventEncryptionParametersService,
			final ReturnCodesMappingTableService returnCodesMappingTableService,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient,
			final SignatureKeystoreService<Alias> signatureKeystoreService,
			final Random random) {
		this.objectMapper = objectMapper;
		this.extractVCCService = extractVCCService;
		this.verificationRepository = verificationRepository;
		this.electionEventEncryptionParametersService = electionEventEncryptionParametersService;
		this.returnCodesMappingTableService = returnCodesMappingTableService;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
		this.signatureKeystoreService = signatureKeystoreService;
		this.random = random;
	}

	/**
	 * Calculates in interaction with the control components the short vote cast return code based on the confirmation message received by the voting
	 * client.
	 *
	 * @param tenantId            tenant identifier.
	 * @param electionEventId     election event identifier.
	 * @param verificationCardId  verification card id
	 * @param confirmationMessage The confirmation message received by the voting client
	 * @return An object cast code message that contains the short vote cast return code
	 */
	@SuppressWarnings("java:S117")
	public ShortVoteCastReturnCodeAndComputeResults retrieveShortVoteCastCode(final String tenantId, final String electionEventId,
			final String verificationCardId, final TraceableConfirmationMessage confirmationMessage)
			throws ResourceNotFoundException, IOException {

		final Verification verification = verificationRepository.findByTenantIdElectionEventIdVerificationCardId(tenantId, electionEventId,
				verificationCardId);
		final String verificationCardSetId = verification.getVerificationCardSetId();

		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		LOGGER.info("Generating the vote cast code... [contextIds: {}]", contextIds);

		// Create VotingServerConfirmPayload to send.
		final VotingServerConfirmPayload votingServerConfirmPayload = createVotingServerConfirmPayload(confirmationMessage, contextIds);

		// Ask the control components to compute the long vote cast return code shares lCC_j_id.
		final List<LongVoteCastReturnCodesShare> longVoteCastReturnCodesShares =
				collectLongVoteCastReturnCodeShares(contextIds, votingServerConfirmPayload);

		// Retrieve short codes by combining CCR shares and looking up the CMTable.
		final List<GqElement> lVCCShares = longVoteCastReturnCodesShares.stream()
				.map(LongVoteCastReturnCodesShare::longVoteCastReturnCodeShare)
				.toList();

		final ExtractVCCContext extractVCCContext = new ExtractVCCContext(votingServerConfirmPayload.getEncryptionGroup(), electionEventId);

		final SortedMap<String, String> CMtable = returnCodesMappingTableService.retrieveReturnCodesMappingTable(verificationCardSetId);
		final ExtractVCCInput extractVCCInput = new ExtractVCCInput.Builder()
				.setLongVoteCastReturnCodeShares(lVCCShares)
				.setVerificationCardId(verificationCardId)
				.setReturnCodesMappingTable(CMtable)
				.build();
		final ExtractVCCOutput voteCastReturnCodeOutput = extractVCCService.extractVCC(extractVCCContext, extractVCCInput);

		// Prepare response.
		final ShortVoteCastReturnCodeAndComputeResults shortVoteCastReturnCodeComputeResults = new ShortVoteCastReturnCodeAndComputeResults();
		shortVoteCastReturnCodeComputeResults.setShortVoteCastReturnCode(voteCastReturnCodeOutput.shortVoteCastReturnCode());
		shortVoteCastReturnCodeComputeResults.setComputationResults(objectMapper.writeValueAsString(longVoteCastReturnCodesShares));

		return shortVoteCastReturnCodeComputeResults;
	}

	private VotingServerConfirmPayload createVotingServerConfirmPayload(final TraceableConfirmationMessage confirmationMessage,
			final ContextIds contextIds)
			throws ResourceNotFoundException, IOException {

		final String electionEventId = contextIds.electionEventId();

		// Retrieve group.
		final ElectionEventEntity electionEventEntity = electionEventEncryptionParametersService.retrieveElectionEventEncryptionParameters(
				electionEventId);
		final GqGroup gqGroup = objectMapper.readValue(electionEventEntity.getEncryptionGroup(), GqGroup.class);

		// Create confirmation key.
		final String confirmationCodeString = new String(Base64.getDecoder().decode(confirmationMessage.getConfirmationKey()),
				StandardCharsets.UTF_8);
		final BigInteger confirmationCodeValue = new BigInteger(confirmationCodeString);
		final GqElement element = GqElementFactory.fromValue(confirmationCodeValue, gqGroup);

		final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, element);
		final String requestId = random.genRandomBase32String(REQUEST_ID_LENGTH);

		// Create and sign payload.
		final VotingServerConfirmPayload votingServerConfirmPayload = new VotingServerConfirmPayload(gqGroup, confirmationKey, requestId);
		final CryptoPrimitivesPayloadSignature signature = generateSignature(votingServerConfirmPayload, contextIds);
		votingServerConfirmPayload.setSignature(signature);

		LOGGER.info("Successfully signed the voting server confirm payload. [contextIds: {}]", contextIds);

		return votingServerConfirmPayload;
	}

	private CryptoPrimitivesPayloadSignature generateSignature(final VotingServerConfirmPayload confirmationKey, final ContextIds contextIds) {
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final Hashable additionalContextData = ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId,
				verificationCardId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(confirmationKey, additionalContextData);

			return new CryptoPrimitivesPayloadSignature(signature, null);

		} catch (final SignatureException se) {
			final String message = String.format("Failed to sign the voting server confirm payload. [contextIds: %s]", contextIds);
			throw new IllegalStateException(message, se);
		}
	}

	private List<LongVoteCastReturnCodesShare> collectLongVoteCastReturnCodeShares(final ContextIds contextIds,
			final VotingServerConfirmPayload votingServerConfirmPayload)
			throws ResourceNotFoundException {

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final List<ControlComponentlVCCSharePayload> longReturnCodesSharePayloads = RetrofitConsumer.processResponse(
				messageBrokerOrchestratorClient.getLongVoteCastReturnCodesContributionsNew(electionEventId, verificationCardSetId, verificationCardId,
						votingServerConfirmPayload));

		// Vote Cast Return Code computation response correctly received.
		LOGGER.info("Successfully retrieved the Long Vote Cast Return Code shares. [contextIds: {}]", contextIds);

		verifyPayloadSignatures(contextIds, longReturnCodesSharePayloads);
		LOGGER.info("Successfully verified the Long Vote Cast Return Code shares. [contextIds: {}]", contextIds);

		return longReturnCodesSharePayloads.stream()
				.map(ControlComponentlVCCSharePayload::getLongVoteCastReturnCodesShare)
				.toList();

	}

	private void verifyPayloadSignatures(final ContextIds contextIds,
			final List<ControlComponentlVCCSharePayload> controlComponentlVCCSharePayloads) {
		for (final ControlComponentlVCCSharePayload payload : controlComponentlVCCSharePayloads) {
			final int nodeId = payload.getLongVoteCastReturnCodesShare().nodeId();
			final boolean signatureValid;
			try {
				signatureValid = signatureKeystoreService.verifySignature(
						Alias.getControlComponentByNodeId(nodeId),
						payload,
						ChannelSecurityContextData.controlComponentlVCCShare(
								nodeId,
								contextIds.electionEventId(),
								contextIds.verificationCardSetId(),
								contextIds.verificationCardId()),
						payload.getSignature().signatureContents());
			} catch (final SignatureException e) {
				throw new IllegalStateException(
						String.format("Could not verify the signature of the Control Component lVCC Share payload. [nodeId: %s, contextIds: %s]",
								nodeId, contextIds));
			}
			if (!signatureValid) {
				throw new InvalidPayloadSignatureException(ControlComponentlVCCSharePayload.class,
						String.format("[nodeId: %s, contextIds: %s]", nodeId, contextIds));
			}
		}
	}

}
