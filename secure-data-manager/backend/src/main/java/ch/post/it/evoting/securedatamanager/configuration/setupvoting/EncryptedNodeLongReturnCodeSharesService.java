/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import java.security.SignatureException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ChoiceCodeGenerationDTO;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

/**
 * Allows to combine the node contributions responses.
 */
@Service
@ConditionalOnProperty("role.isConfig")
public class EncryptedNodeLongReturnCodeSharesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(EncryptedNodeLongReturnCodeSharesService.class);

	private final NodeContributionsResponsesService nodeContributionsResponsesService;
	private final SignatureKeystore<Alias> signatureKeystoreService;

	private final VotingCardSetRepository votingCardSetRepository;

	public EncryptedNodeLongReturnCodeSharesService(
			final NodeContributionsResponsesService nodeContributionsResponsesService,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystore<Alias> signatureKeystoreService,
			final VotingCardSetRepository votingCardSetRepository) {
		this.nodeContributionsResponsesService = nodeContributionsResponsesService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.votingCardSetRepository = votingCardSetRepository;
	}

	/**
	 * Loads all node contributions responses into an {@link EncryptedNodeLongReturnCodeShares} for the given {@code electionEventId} and
	 * {@code verificationCardSetId}.
	 *
	 * @param electionEventId       the node contributions responses' election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the node contributions responses' verification card set id. Must be non-null and a valid UUID.
	 * @return an {@link EncryptedNodeLongReturnCodeShares}
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 */
	public EncryptedNodeLongReturnCodeShares load(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		LOGGER.info("Loading the node contributions. [electionEventId: {}, verificationCardSetId: {}]", electionEventId, verificationCardSetId);

		final List<List<ChoiceCodeGenerationDTO<ControlComponentCodeSharesPayload>>> nodeContributionsResponses =
				nodeContributionsResponsesService.load(electionEventId, verificationCardSetId);

		if (nodeContributionsResponses.isEmpty()) {
			throw new IllegalStateException(
					String.format("No node contributions responses. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
							verificationCardSetId));
		}

		checkState(nodeContributionsResponses.parallelStream().flatMap(Collection::stream)
						.map(ChoiceCodeGenerationDTO::getPayload)
						.allMatch(this::verifySignature),
				"All return code generation response payloads must have a valid signature. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);

		checkState(IntStream.range(0, nodeContributionsResponses.size()).parallel()
						.allMatch(i -> nodeContributionsResponses.get(i).size() == NODE_IDS.size() && nodeContributionsResponses.get(i).stream()
								.allMatch(nodeContributionResponse -> nodeContributionResponse.getPayload().getChunkId() == i)),
				"The chunk ID sequence is interrupted or incomplete. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
				verificationCardSetId);

		checkState(nodeContributionsResponses.parallelStream().flatMap(Collection::stream)
						.map(ChoiceCodeGenerationDTO::getPayload)
						.allMatch(payload -> electionEventId.equals(payload.getElectionEventId()) && verificationCardSetId.equals(
								payload.getVerificationCardSetId())),
				"All return code generation response payload must be related to the correct election event id and "
						+ "verification card set id. [electionEventId: {}, verificationCardSetId: {}]", electionEventId, verificationCardSetId);

		final List<EncryptedSingleNodeLongReturnCodeShares> encryptedSingleNodeLongReturnCodesGenerationValues = NODE_IDS.stream()
				.parallel()
				.map(nodeId -> {
					final List<ReturnCodeGenerationOutput> list = nodeContributionsResponses.stream()
							.flatMap(Collection::stream)
							.map(ChoiceCodeGenerationDTO::getPayload)
							.filter(controlComponentCodeSharesPayload -> controlComponentCodeSharesPayload.getNodeId() == nodeId)
							.map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
							.flatMap(Collection::stream)
							.map(returnCodeGenerationOutput -> new ReturnCodeGenerationOutput(returnCodeGenerationOutput.verificationCardId(),
									returnCodeGenerationOutput.exponentiatedEncryptedPartialChoiceReturnCodes(),
									returnCodeGenerationOutput.exponentiatedEncryptedConfirmationKey())).toList();

					final List<String> verificationCardIds = new ArrayList<>();
					final List<ElGamalMultiRecipientCiphertext> partialChoiceReturnCodes = new ArrayList<>();
					final List<ElGamalMultiRecipientCiphertext> confirmationKeys = new ArrayList<>();

					for (final ReturnCodeGenerationOutput output : list) {
						verificationCardIds.add(output.verificationCardId);
						partialChoiceReturnCodes.add(output.exponentiatedEncryptedPartialChoiceReturnCodes);
						confirmationKeys.add(output.exponentiatedEncryptedConfirmationKey);
					}

					return new EncryptedSingleNodeLongReturnCodeShares.Builder()
							.setNodeId(nodeId)
							.setVerificationCardIds(verificationCardIds)
							.setExponentiatedEncryptedPartialChoiceReturnCodes(partialChoiceReturnCodes)
							.setExponentiatedEncryptedConfirmationKeys(confirmationKeys)
							.build();
				}).toList();

		try {
			final String votingCardSetId = votingCardSetRepository.getVotingCardSetId(verificationCardSetId);
			final int numberOfVotingCards = votingCardSetRepository.getNumberOfVotingCards(electionEventId, votingCardSetId);
			encryptedSingleNodeLongReturnCodesGenerationValues.forEach(e -> checkState(e.getVerificationCardIds().size() == numberOfVotingCards,
					"The number of verification card ids does not match the expected number of voting cards for this verification card set ID. "
							+ "[electionEventId: %s, verificationCardSetId: %s, actualVerificationCardSetIdsCount: %s, expectedVerificationCardSetIdsCount: %s]",
					electionEventId, verificationCardSetId, e.getVerificationCardIds().size(), numberOfVotingCards));
		} catch (final ResourceNotFoundException e) {
			throw new IllegalStateException(String.format(
					"Cannot get the voting card set id. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}

		LOGGER.info("Node contributions successfully loaded. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		return new EncryptedNodeLongReturnCodeShares.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardIds(encryptedSingleNodeLongReturnCodesGenerationValues.get(0).getVerificationCardIds())
				.setNodeReturnCodesValues(encryptedSingleNodeLongReturnCodesGenerationValues)
				.build();
	}

	private boolean verifySignature(final ControlComponentCodeSharesPayload payload) {
		final int nodeId = payload.getNodeId();
		final String electionEventId = payload.getElectionEventId();
		final String verificationCardSetId = payload.getVerificationCardSetId();
		final int chunkId = payload.getChunkId();

		final CryptoPrimitivesSignature signature = payload.getSignature();

		checkState(signature != null,
				"The signature of the control component code shares payload is null. [nodeId: %s, electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
				nodeId, electionEventId, verificationCardSetId, chunkId);

		try {
			return signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(nodeId), payload,
					ChannelSecurityContextData.controlComponentCodeShares(nodeId, electionEventId, verificationCardSetId),
					signature.signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format(
					"Cannot verify the signature of the control component code shares payload. [nodeId: %s, electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
					nodeId, electionEventId, verificationCardSetId, chunkId), e);
		}
	}

	private record ReturnCodeGenerationOutput(String verificationCardId,
											  ElGamalMultiRecipientCiphertext exponentiatedEncryptedPartialChoiceReturnCodes,
											  ElGamalMultiRecipientCiphertext exponentiatedEncryptedConfirmationKey) {
	}

}
