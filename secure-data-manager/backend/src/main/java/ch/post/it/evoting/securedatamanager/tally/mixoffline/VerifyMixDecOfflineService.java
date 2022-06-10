/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.common.collect.Iterables;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.tally.VerifyMixDecInput;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.tally.ControlComponentBallotBoxPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.tally.ControlComponentShufflePayloadFileRepository;

/**
 * Handles the verifying mixing and decryption step of the offline mixing.
 */
@Service
public class VerifyMixDecOfflineService {

	private final ControlComponentBallotBoxPayloadFileRepository ballotBoxPayloadFileRepository;
	private final ControlComponentShufflePayloadFileRepository shufflePayloadFileRepository;
	private final VerifyMixDecOfflineAlgorithm verifyMixDecOfflineAlgorithm;

	VerifyMixDecOfflineService(final ControlComponentBallotBoxPayloadFileRepository ballotBoxPayloadFileRepository,
			final ControlComponentShufflePayloadFileRepository shufflePayloadFileRepository,
			final VerifyMixDecOfflineAlgorithm verifyMixDecOfflineAlgorithm) {
		this.ballotBoxPayloadFileRepository = ballotBoxPayloadFileRepository;
		this.shufflePayloadFileRepository = shufflePayloadFileRepository;
		this.verifyMixDecOfflineAlgorithm = verifyMixDecOfflineAlgorithm;
	}

	/**
	 * Verifies the control-component's mixing and decryption proofs.
	 *
	 * @param electionEventId                the identifier of the election. Must be non-null and a valid UUID.
	 * @param ballotId                       the identifier of the ballot. Must be non-null and a valid UUID.
	 * @param ballotBoxId                    the identifier of the ballot box. Must be non-null and a valid UUID.
	 * @param numberOfAllowedWriteInsPlusOne the number of write-ins + 1. Must be greater or equal to 1.
	 * @param electionEventContext           the election event context. Must be non-null.
	 * @return the control component shuffle payload of the last node.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any of the IDs is not a valid UUID.
	 * @throws IllegalArgumentException  if number of write-ins + 1 is strictly smaller than 1.
	 */
	public ControlComponentShufflePayload verifyMixDecrypt(final String electionEventId, final String ballotId, final String ballotBoxId,
			final int numberOfAllowedWriteInsPlusOne, final ElectionEventContext electionEventContext) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);
		checkNotNull(electionEventContext);
		checkArgument(numberOfAllowedWriteInsPlusOne >= 1, "The number of allowed write-ins + 1 must be at least 1.");

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = GroupVector.from(
				ballotBoxPayloadFileRepository.getPayload(electionEventId, ballotId, ballotBoxId).getEncryptedVotes());

		final List<ControlComponentShufflePayload> shufflePayloads = Constants.NODE_IDS.stream()
				.map(nodeId -> shufflePayloadFileRepository.getPayload(electionEventId, ballotId, ballotBoxId, nodeId))
				.toList();
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = shufflePayloads.stream()
				.map(ControlComponentShufflePayload::getVerifiableShuffle)
				.toList();
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = shufflePayloads.stream()
				.map(ControlComponentShufflePayload::getVerifiableDecryptions)
				.toList();

		final ElGamalMultiRecipientPublicKey electionPublicKey = electionEventContext.getElectionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKey = electionEventContext.getCombinedControlComponentPublicKeys()
				.stream()
				.map(ControlComponentPublicKeys::ccmElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = electionEventContext.getElectoralBoardPublicKey();

		final VerifyMixDecOfflineContext context = new VerifyMixDecOfflineContext(electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne);
		final VerifyMixDecInput input = new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
				electionPublicKey, ccmElectionPublicKey, electoralBoardPublicKey);

		checkState(verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, input),
				"The online control-component's mixing and decryption proofs are invalid. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
				electionEventId, ballotId, ballotBoxId);

		return Iterables.getLast(shufflePayloads);
	}

}
