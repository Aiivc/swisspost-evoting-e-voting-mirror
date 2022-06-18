/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.controlcomponents.tally.mixonline.VerifyMixDecOnlineService.VerifyMixDecOnlineContext;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.controlcomponents.CcmjElectionKeysService;
import ch.post.it.evoting.controlcomponents.ElectionContextEntity;
import ch.post.it.evoting.controlcomponents.ElectionContextService;
import ch.post.it.evoting.controlcomponents.EncryptedVerifiableVoteService;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.domain.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.tally.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.domain.tally.VerifyMixDecInput;

@Service
class MixDecryptService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptService.class);
	private static final int GRACE_PERIOD = 3600;

	private final BallotBoxService ballotBoxService;
	private final ElectionContextService electionContextService;
	private final MixDecOnlineService mixDecOnlineService;
	private final CcmjElectionKeysService ccmjElectionKeysService;
	private final VerifyMixDecOnlineService verifyMixDecOnlineService;
	private final MixnetInitialCiphertextsAlgorithm mixnetInitialCiphertextsAlgorithm;
	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;

	@Value("${nodeID}")
	private int nodeId;

	MixDecryptService(
			final BallotBoxService ballotBoxService,
			final ElectionContextService electionContextService,
			final MixDecOnlineService mixDecOnlineService,
			final CcmjElectionKeysService ccmjElectionKeysService,
			final VerifyMixDecOnlineService verifyMixDecOnlineService,
			final MixnetInitialCiphertextsAlgorithm mixnetInitialCiphertextsAlgorithm,
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService) {
		this.ballotBoxService = ballotBoxService;
		this.electionContextService = electionContextService;
		this.mixDecOnlineService = mixDecOnlineService;
		this.ccmjElectionKeysService = ccmjElectionKeysService;
		this.verifyMixDecOnlineService = verifyMixDecOnlineService;
		this.mixnetInitialCiphertextsAlgorithm = mixnetInitialCiphertextsAlgorithm;
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
	}

	@Transactional
	public MixDecryptServiceOutput performMixDecrypt(final String electionEventId, final String ballotBoxId,
			final List<ControlComponentShufflePayload> shufflePayloadsInput) {

		List<ControlComponentShufflePayload> shufflePayloads = List.copyOf(shufflePayloadsInput);

		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(shufflePayloadsInput);

		validateConsistency(electionEventId, ballotBoxId, shufflePayloads);

		final BallotBoxEntity ballotBoxEntity = ballotBoxService.getBallotBox(ballotBoxId);
		final int numberOfWriteInsPlusOne = ballotBoxEntity.getNumberOfWriteInsPlusOne();
		final String verificationCardSetId = ballotBoxEntity.getVerificationCardSetEntity().getVerificationCardSetId();
		final ElGamalMultiRecipientPublicKey electionPublicKey = electionContextService.getElectionPublicKey(electionEventId);
		final List<EncryptedVerifiableVote> confirmedVotes = encryptedVerifiableVoteService.getConfirmedVotes(verificationCardSetId);

		final Map<String, ElGamalMultiRecipientCiphertext> confirmedEncryptedVotes = confirmedVotes.stream()
				.collect(Collectors.toMap(encryptedVerifiableVote -> encryptedVerifiableVote.contextIds().verificationCardId(),
						EncryptedVerifiableVote::encryptedVote));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = mixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(
				numberOfWriteInsPlusOne, confirmedEncryptedVotes, electionPublicKey);
		LOGGER.info("Mixnet initial ciphertexts retrieved. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = electionContextService.getElectoralBoardPublicKey(electionEventId);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = electionContextService.getCcmElectionPublicKeys(
				electionEventId);
		final List<VerifiableDecryptions> precedingVerifiableDecryptions = shufflePayloads.stream()
				.map(ControlComponentShufflePayload::getVerifiableDecryptions)
				.toList();

		// The first node has nothing to verify.
		if (nodeId != 1) {
			final VerifyMixDecOnlineContext verifyMixDecOnlineContext = new VerifyMixDecOnlineContext(nodeId, electionEventId, ballotBoxId,
					numberOfWriteInsPlusOne);

			final List<VerifiableShuffle> precedingVerifiableShuffledVotes = shufflePayloads.stream()
					.map(ControlComponentShufflePayload::getVerifiableShuffle)
					.toList();
			final VerifyMixDecInput verifyMixDecInput = new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes,
					precedingVerifiableDecryptions, electionPublicKey, ccmElectionPublicKeys, electoralBoardPublicKey);

			if (!verifyMixDecOnlineService.verifyMixDecOnline(verifyMixDecOnlineContext, verifyMixDecInput)) {
				throw new IllegalStateException(String.format(
						"The preceding control-component's mixing and decryption proofs are invalid. [electionEventId: %s, ballotBoxId: %s]",
						electionEventId, ballotBoxId));
			}
			LOGGER.info("The preceding control-component's mixing and decryption proofs are valid. [electionEventId: {}, ballotBoxId: {}]",
					electionEventId, ballotBoxId);
		}

		final MixDecryptContext mixDecryptContext = new MixDecryptContext(electionEventId, ballotBoxId, numberOfWriteInsPlusOne);
		final ElGamalMultiRecipientPrivateKey ccmjElectionSecretKey = ccmjElectionKeysService.getCcmjElectionKeyPair(electionEventId).getPrivateKey();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> partiallyDecryptedVotes;
		if (nodeId == 1) {
			partiallyDecryptedVotes = initialCiphertexts;
		} else {
			partiallyDecryptedVotes = precedingVerifiableDecryptions.get(precedingVerifiableDecryptions.size() - 1).getCiphertexts();
		}
		final MixDecryptInput mixDecryptInput = new MixDecryptInput(partiallyDecryptedVotes, ccmElectionPublicKeys, electoralBoardPublicKey,
				ccmjElectionSecretKey);

		final MixDecryptOutput mixDecryptOutput = mixDecOnlineService.mixDecOnline(mixDecryptContext, mixDecryptInput);
		LOGGER.info("Ballot box successfully mixed. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		final GqGroup encryptionGroup = electionPublicKey.getGroup();
		final VerifiableDecryptions verifiableDecryptions = mixDecryptOutput.verifiableDecryptions();
		final VerifiableShuffle verifiableShuffle = mixDecryptOutput.verifiableShuffle();
		final ControlComponentShufflePayload controlComponentShufflePayload = new ControlComponentShufflePayload(
				encryptionGroup, electionEventId,
				ballotBoxId, nodeId, verifiableDecryptions, verifiableShuffle);
		LOGGER.info("Control component shuffle payload retrieved. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		final ControlComponentBallotBoxPayload controlComponentBallotBoxPayload = new ControlComponentBallotBoxPayload(encryptionGroup,
				electionEventId, ballotBoxId, nodeId, confirmedVotes);

		return new MixDecryptServiceOutput(controlComponentBallotBoxPayload, controlComponentShufflePayload);
	}

	private void validateConsistency(final String electionEventId, final String ballotBoxId,
			final List<ControlComponentShufflePayload> shufflePayloads) {
		validateShufflePayload(electionEventId, ballotBoxId, shufflePayloads);
		validateMixIsAllowed(electionEventId, ballotBoxId, LocalDateTime::now);
	}

	@VisibleForTesting
	void validateShufflePayload(final String electionEventId, final String ballotBoxId,
			final List<ControlComponentShufflePayload> shufflePayloads) {
		checkArgument(shufflePayloads.size() == nodeId - 1,
				"There must be exactly the expected number of shuffle payloads. [expected: %s, actual: %s]", nodeId - 1, shufflePayloads.size());

		final GqGroup expectedGqGroup = electionContextService.getElectionPublicKey(electionEventId).getGroup();

		shufflePayloads.forEach(payload -> {
			checkState(electionEventId.equals(payload.getElectionEventId()),
					"Election event ID must be identical in shuffle payload. [expected: %s, actual: %s]", electionEventId,
					payload.getElectionEventId());
			checkState(ballotBoxId.equals(payload.getBallotBoxId()),
					"Ballot box ID must be identical in shuffle payload. [expected: %s, actual: %s]", ballotBoxId,
					payload.getBallotBoxId());
			checkState(expectedGqGroup.equals(payload.getEncryptionGroup()),
					"Gq groups must be identical in shuffle payload. [expected: %s, actual: %s]", expectedGqGroup,
					payload.getEncryptionGroup());
		});

		final Set<Integer> actualPayloadNodeIds = shufflePayloads.stream()
				.map(ControlComponentShufflePayload::getNodeId)
				.collect(Collectors.toSet());
		final Set<Integer> expectedPayloadNodeIds = IntStream.range(1, nodeId).boxed().collect(Collectors.toSet());

		checkState(actualPayloadNodeIds.containsAll(expectedPayloadNodeIds),
				"Payloads must come from expected nodes. [expected: %s, actual: %s]", expectedPayloadNodeIds, actualPayloadNodeIds);
	}

	@VisibleForTesting
	void validateMixIsAllowed(final String electionEventId, final String ballotBoxId, final Supplier<LocalDateTime> now) {
		final BallotBoxEntity ballotBoxEntity = ballotBoxService.getBallotBox(ballotBoxId);
		final ElectionContextEntity electionContextEntity = electionContextService.getElectionContextEntity(electionEventId);

		boolean afterGracePeriod = now.get().isAfter(electionContextEntity.getFinishTime().plusSeconds(GRACE_PERIOD));

		// Test ballot boxes can be mixed and decrypted at any time. Real ballot boxes can be mixed and decrypted only after the election event period ended.
		checkState(ballotBoxEntity.isTestBallotBox() || afterGracePeriod,
				"The ballot box can not be mixed. [isTestBallotBox: %s, finishTime: %s, electionEventId: %s, ballotBoxId: %s]",
				ballotBoxEntity.isTestBallotBox(), electionContextEntity.getFinishTime(), electionEventId, ballotBoxId);
	}

	record MixDecryptServiceOutput(ControlComponentBallotBoxPayload controlComponentBallotBoxPayload,
								   ControlComponentShufflePayload controlComponentShufflePayload) {

		MixDecryptServiceOutput {
			checkNotNull(controlComponentBallotBoxPayload);
			checkNotNull(controlComponentShufflePayload);
		}

	}

}
