/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static com.google.common.base.Preconditions.checkArgument;

import java.io.IOException;
import java.security.SignatureException;
import java.util.Arrays;
import java.util.List;
import java.util.SortedMap;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.election.model.vote.Vote;
import ch.post.it.evoting.domain.returncodes.ComputeResults;
import ch.post.it.evoting.domain.returncodes.ShortChoiceReturnCodeAndComputeResults;
import ch.post.it.evoting.domain.returncodes.VoteAndComputeResults;
import ch.post.it.evoting.domain.voting.sendvote.CombinedPartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.domain.voting.sendvote.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.voting.sendvote.EncryptedVerifiableVotePayload;
import ch.post.it.evoting.domain.voting.sendvote.LongChoiceReturnCodesShare;
import ch.post.it.evoting.domain.voting.sendvote.LongChoiceReturnCodesSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.verification.Verification;
import ch.post.it.evoting.votingserver.voteverification.domain.model.verification.VerificationRepository;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCContext;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCInput;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCOutput;
import ch.post.it.evoting.votingserver.voteverification.voting.sendvote.ExtractCRCService;

/**
 * Generate the short choice return codes based on the encrypted partial choice return codes - in interaction with the control components.
 */
@Stateless
public class ChoiceReturnCodesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ChoiceReturnCodesService.class);
	private static final String GROUP_ATTRIBUTE = "group";

	private final ObjectMapper objectMapper;
	private final ExtractCRCService extractCRCService;
	private final VerificationRepository verificationRepository;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;
	private final ReturnCodesMappingTableService returnCodesMappingTableService;
	private final ElectionEventService electionEventEncryptionParametersService;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;
	private final Random random;

	@Inject
	ChoiceReturnCodesService(
			final ObjectMapper objectMapper,
			final ExtractCRCService extractCRCService,
			final VerificationRepository verificationRepository,
			final SignatureKeystoreService<Alias> signatureKeystoreService,
			final ElectionEventService electionEventEncryptionParametersService,
			final ReturnCodesMappingTableService returnCodesMappingTableService,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient,
			final Random random) {

		this.objectMapper = objectMapper;
		this.extractCRCService = extractCRCService;
		this.verificationRepository = verificationRepository;
		this.signatureKeystoreService = signatureKeystoreService;
		this.electionEventEncryptionParametersService = electionEventEncryptionParametersService;
		this.returnCodesMappingTableService = returnCodesMappingTableService;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
		this.random = random;
	}

	/**
	 * Retrieves the Short Choice Return Codes from the vote with the help of the control components.
	 *
	 * @param tenantId              the tenant id.
	 * @param electionEventId       the election event id.
	 * @param verificationCardId    the verification card id.
	 * @param voteAndComputeResults the object containing the vote and optionally previous computation results.
	 * @return the Short Choice Return Codes.
	 * @throws IOException               if any deserialization error occurs.
	 * @throws ResourceNotFoundException if an error occurs while accessing the database or calling the orchestrator.
	 * @throws IllegalStateException     if an error occurs signing the encrypted verifiable vote payload.
	 */
	@SuppressWarnings("java:S117")
	public ShortChoiceReturnCodeAndComputeResults retrieveShortChoiceReturnCodes(final String tenantId, final String electionEventId,
			final String verificationCardId, final VoteAndComputeResults voteAndComputeResults) throws IOException, ResourceNotFoundException {

		final Vote vote = voteAndComputeResults.getVote();
		final Verification verification = verificationRepository.findByTenantIdElectionEventIdVerificationCardId(tenantId, electionEventId,
				verificationCardId);
		final String verificationCardSetId = verification.getVerificationCardSetId();

		checkArgument(vote.getElectionEventId().equals(electionEventId));
		checkArgument(vote.getVerificationCardSetId().equals(verificationCardSetId));
		checkArgument(vote.getVerificationCardId().equals(verificationCardId));

		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		final List<LongChoiceReturnCodesSharePayload> longChoiceReturnCodesSharePayloads;

		final ComputeResults computeResults = voteAndComputeResults.getComputeResults();
		if (computeResults != null && computeResults.getComputationResults() != null && !computeResults.getComputationResults().isEmpty()) {
			LOGGER.info("Long Choice Return Codes previously computed, extracting short codes. [contextIds: {}]", contextIds);

			// The long Choice Return Codes have been previously computed. This can happen during a re-login event.
			final String computationResultsString = computeResults.getComputationResults();
			longChoiceReturnCodesSharePayloads = Arrays.asList(
					objectMapper.readValue(computationResultsString, LongChoiceReturnCodesSharePayload[].class));
		} else {
			LOGGER.info("Long Choice Return Codes not previously computed, requesting control components. [contextIds: {}]", contextIds);

			// Transform Vote to EncryptedVerifiableVote.
			final EncryptedVerifiableVote encryptedVerifiableVote = voteToVerifiableVote(electionEventId, verificationCardSetId,
					verificationCardId, vote);

			// Create and sign EncryptedVerifiableVotePayload with secret signing key.
			final GqGroup gqGroup = encryptedVerifiableVote.encryptedVote().getGroup();
			final String requestId = random.genRandomBase32String(32);
			final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload = new EncryptedVerifiableVotePayload(gqGroup, encryptedVerifiableVote,
					requestId);
			final byte[] signature;
			try {
				signature = signatureKeystoreService.generateSignature(encryptedVerifiableVotePayload,
						ChannelSecurityContextData.encryptedVote(electionEventId, verificationCardSetId, verificationCardId));
			} catch (final SignatureException e) {
				throw new IllegalStateException(String.format("Could not sign encrypted verifiable vote payload. [contextIds: %s]", contextIds));
			}
			encryptedVerifiableVotePayload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

			// Ask the control components to partially decrypt the pCC.
			final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads = decryptEncryptedPartialChoiceReturnCodes(
					contextIds, encryptedVerifiableVotePayload);

			verifyPCCPayloads(partiallyDecryptedEncryptedPCCPayloads);

			// Combine response payloads.
			final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPCCPayloads = new CombinedPartiallyDecryptedEncryptedPCCPayload(
					partiallyDecryptedEncryptedPCCPayloads);

			// Ask the control components to compute the Long Choice Return Codes shares. The DecryptPCC_j will be done at same time by the CCs.
			longChoiceReturnCodesSharePayloads = retrieveLongChoiceReturnCodesShares(contextIds, combinedPCCPayloads);
		}

		// Retrieve short Choice Return Codes by combining CCR shares and looking up the CMTable.
		final List<GroupVector<GqElement, GqGroup>> lCCShares = getLCCShares(longChoiceReturnCodesSharePayloads);
		final ExtractCRCContext extractCRCContext = new ExtractCRCContext.Builder()
				.setEncryptionGroup(lCCShares.get(0).getGroup())
				.setTenantId(tenantId)
				.setElectionEventId(electionEventId)
				.setBallotId(vote.getBallotId())
				.build();

		final SortedMap<String, String> CMtable = returnCodesMappingTableService.retrieveReturnCodesMappingTable(verificationCardSetId);
		final ExtractCRCInput extractCRCInput = new ExtractCRCInput.Builder()
				.setLongChoiceReturnCodeShares(lCCShares)
				.setVerificationCardId(verificationCardId)
				.setReturnCodesMappingTable(CMtable)
				.build();
		final ExtractCRCOutput shortChoiceReturnCodesOutput = extractCRCService.extractCRC(extractCRCContext, extractCRCInput);

		LOGGER.info("Short Choice Return Codes successfully retrieved. [contextIds: {}]", contextIds);

		return createResponse(shortChoiceReturnCodesOutput.getShortChoiceReturnCodes(), longChoiceReturnCodesSharePayloads);
	}

	private void verifyPCCPayloads(List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads) {

		boolean isGqGroupEquals = partiallyDecryptedEncryptedPCCPayloads.stream()
				.map(PartiallyDecryptedEncryptedPCCPayload::getEncryptionGroup)
				.distinct()
				.count() == 1;

		if (!isGqGroupEquals) {
			throw new IllegalStateException("GqGroup is not identical for all the payloads.");
		}

		boolean isContextIdsEquals = partiallyDecryptedEncryptedPCCPayloads.stream()
				.map(PartiallyDecryptedEncryptedPCCPayload::getPartiallyDecryptedEncryptedPCC)
				.map(PartiallyDecryptedEncryptedPCC::getContextIds)
				.distinct()
				.count() == 1;

		if (!isContextIdsEquals) {
			throw new IllegalStateException("ContextIds are not identical for all the payloads.");
		}
	}

	/**
	 * Converts the {@link Vote} to a {@link EncryptedVerifiableVote}.
	 */
	private EncryptedVerifiableVote voteToVerifiableVote(final String electionEventId, final String verificationCardSetId,
			final String verificationCardId, final Vote vote) throws IOException, ResourceNotFoundException {

		// Retrieve group.
		final ElectionEventEntity electionEventEncryptionParametersEntity = electionEventEncryptionParametersService.retrieveElectionEventEncryptionParameters(
				electionEventId);
		final GqGroup gqGroup = objectMapper.readValue(electionEventEncryptionParametersEntity.getEncryptionGroup(), GqGroup.class);

		// Read ids, encrypted vote and proofs.
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		final ElGamalMultiRecipientCiphertext encryptedVote = objectMapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readValue(vote.getEncryptedVote(), ElGamalMultiRecipientCiphertext.class);

		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = objectMapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readValue(vote.getExponentiatedEncryptedVote(), ElGamalMultiRecipientCiphertext.class);

		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = objectMapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readValue(vote.getEncryptedPartialChoiceReturnCodes(), ElGamalMultiRecipientCiphertext.class);

		final ExponentiationProof exponentiationProof = objectMapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readValue(vote.getExponentiationProof(), ExponentiationProof.class);

		final PlaintextEqualityProof plaintextEqualityProof = objectMapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readValue(vote.getPlaintextEqualityProof(), PlaintextEqualityProof.class);

		return new EncryptedVerifiableVote(contextIds, encryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes,
				exponentiationProof, plaintextEqualityProof);
	}

	/**
	 * Calls the orchestrator which asks the control components to execute PartialDecryptPCC_j algorithm and collects their contributions.
	 */
	private List<PartiallyDecryptedEncryptedPCCPayload> decryptEncryptedPartialChoiceReturnCodes(final ContextIds contextIds,
			final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload) throws RetrofitException {

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		// Call orchestrator.
		final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads = RetrofitConsumer.processResponse(
				messageBrokerOrchestratorClient.getChoiceReturnCodesPartialDecryptContributions(electionEventId, verificationCardSetId,
						verificationCardId, encryptedVerifiableVotePayload));
		LOGGER.info("Partial decryptions received from the control-components. contextIds: {}]", contextIds);

		return partiallyDecryptedEncryptedPCCPayloads;
	}

	/**
	 * Extracts the lCC shares from the contributions.
	 */
	@VisibleForTesting
	List<GroupVector<GqElement, GqGroup>> getLCCShares(final List<LongChoiceReturnCodesSharePayload> longReturnCodesSharePayloads) {
		return longReturnCodesSharePayloads.stream()
				.map(LongChoiceReturnCodesSharePayload::getLongChoiceReturnCodesShare)
				.map(LongChoiceReturnCodesShare::longChoiceReturnCodeShare)
				.toList();
	}

	/**
	 * Asks the control components to compute the Long Choice Return Codes.
	 */
	private List<LongChoiceReturnCodesSharePayload> retrieveLongChoiceReturnCodesShares(final ContextIds contextIds,
			final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPartiallyDecryptedEncryptedPCCPayload) throws ResourceNotFoundException {

		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final List<LongChoiceReturnCodesSharePayload> longChoiceReturnCodesSharePayloads = RetrofitConsumer.processResponse(
				messageBrokerOrchestratorClient.getLongChoiceReturnCodesContributions(electionEventId, verificationCardSetId, verificationCardId,
						combinedPartiallyDecryptedEncryptedPCCPayload));

		// Choice Return Codes computation response correctly received.
		LOGGER.info("Retrieved the long Choice Return Code shares payloads. [contextIds: {}]", contextIds);
		verifySharesPayloadSignatures(contextIds, longChoiceReturnCodesSharePayloads);

		return longChoiceReturnCodesSharePayloads;
	}

	/**
	 * Verifies the signatures of the received {@link LongChoiceReturnCodesSharePayload}s.
	 */
	private void verifySharesPayloadSignatures(final ContextIds contextIds,
			final List<LongChoiceReturnCodesSharePayload> longChoiceReturnCodesSharePayloads) {
		for (final LongChoiceReturnCodesSharePayload payload : longChoiceReturnCodesSharePayloads) {
			final int nodeId = payload.getLongChoiceReturnCodesShare().nodeId();
			final boolean signatureValid;
			try {
				signatureValid = signatureKeystoreService.verifySignature(
						Alias.getControlComponentByNodeId(nodeId),
						payload,
						ChannelSecurityContextData.lccShare(
								nodeId,
								contextIds.electionEventId(),
								contextIds.verificationCardSetId(),
								contextIds.verificationCardId()),
						payload.getSignature().getSignatureContents());
			} catch (final SignatureException e) {
				throw new IllegalStateException(
						String.format("Could not verify the signature of the long return codes share payload. [nodeId: %s, contextIds: %s]",
								nodeId, contextIds));
			}
			if (!signatureValid) {
				throw new InvalidPayloadSignatureException(LongChoiceReturnCodesSharePayload.class,
						String.format("[nodeId: %s, contextIds: %s]", nodeId, contextIds));
			}
		}
	}

	/**
	 * Creates response containing the computed Short Choice Return Codes.
	 */
	private ShortChoiceReturnCodeAndComputeResults createResponse(final List<String> shortChoiceReturnCodes,
			final List<LongChoiceReturnCodesSharePayload> longChoiceReturnCodesSharePayloads) throws JsonProcessingException {

		final ShortChoiceReturnCodeAndComputeResults shortChoiceReturnCodesComputeResults = new ShortChoiceReturnCodeAndComputeResults();
		shortChoiceReturnCodesComputeResults.setComputationResults(objectMapper.writeValueAsString(longChoiceReturnCodesSharePayloads));

		final String serializedShortChoiceReturnCodes = StringUtils.join(shortChoiceReturnCodes, ';');
		shortChoiceReturnCodesComputeResults.setShortChoiceReturnCodes(serializedShortChoiceReturnCodes);

		return shortChoiceReturnCodesComputeResults;
	}

}
