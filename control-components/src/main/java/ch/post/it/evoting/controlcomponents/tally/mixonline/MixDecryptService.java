/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.controlcomponents.tally.mixonline.VerifyMixDecOnlineService.VerifyMixDecOnlineContext;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponents.CcmjElectionKeysService;
import ch.post.it.evoting.controlcomponents.ElectionContextService;
import ch.post.it.evoting.controlcomponents.EncryptedVerifiableVoteService;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.domain.tally.VerifyMixDecInput;

@Service
class MixDecryptService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptService.class);

	private final BallotBoxService ballotBoxService;
	private final ElectionContextService electionContextService;
	private final MixDecOnlineService mixDecOnlineService;
	private final CcmjElectionKeysService ccmjElectionKeysService;
	private final VerifyMixDecOnlineService verifyMixDecOnlineService;
	private final ControlComponentBallotBoxPayloadService controlComponentBallotBoxPayloadService;
	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;

	@Value("${nodeID}")
	private int nodeId;

	MixDecryptService(
			final BallotBoxService ballotBoxService,
			final ElectionContextService electionContextService,
			final MixDecOnlineService mixDecOnlineService,
			final CcmjElectionKeysService ccmjElectionKeysService,
			final VerifyMixDecOnlineService verifyMixDecOnlineService,
			final ControlComponentBallotBoxPayloadService controlComponentBallotBoxPayloadService,
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService) {
		this.ballotBoxService = ballotBoxService;
		this.electionContextService = electionContextService;
		this.mixDecOnlineService = mixDecOnlineService;
		this.ccmjElectionKeysService = ccmjElectionKeysService;
		this.verifyMixDecOnlineService = verifyMixDecOnlineService;
		this.controlComponentBallotBoxPayloadService = controlComponentBallotBoxPayloadService;
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
	}

	@Transactional
	public MixDecryptServiceOutput performMixDecrypt(final String electionEventId, final String ballotBoxId,
			final List<ControlComponentShufflePayload> shufflePayloads) {

		final BallotBoxEntity ballotBoxEntity = ballotBoxService.getBallotBox(ballotBoxId);
		final int numberOfWriteInsPlusOne = ballotBoxEntity.getNumberOfWriteInsPlusOne();
		final String verificationCardSetId = ballotBoxEntity.getVerificationCardSetEntity().getVerificationCardSetId();
		final ElGamalMultiRecipientPublicKey electionPublicKey = electionContextService.getElectionPublicKey(electionEventId);
		final List<String> confirmedVotes = encryptedVerifiableVoteService.getConfirmedVotes(verificationCardSetId);

		final ControlComponentBallotBoxPayload mixnetInitialPayload = controlComponentBallotBoxPayloadService.getControlComponentBallotBoxPayload(
				electionEventId, ballotBoxId,
				numberOfWriteInsPlusOne, confirmedVotes, electionPublicKey);
		LOGGER.info("Control component ballot box payload retrieved. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = electionContextService.getElectoralBoardPublicKey(electionEventId);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = electionContextService.getCcmElectionPublicKeys(
				electionEventId);
		final List<VerifiableDecryptions> precedingVerifiableDecryptions = shufflePayloads.stream()
				.map(ControlComponentShufflePayload::getVerifiableDecryptions)
				.toList();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = GroupVector.from(
				mixnetInitialPayload.getEncryptedVotes());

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
		final GqElement identity = GqElement.GqElementFactory.fromValue(BigInteger.ONE, encryptionGroup);
		final ElGamalMultiRecipientPublicKey dummyKey = new ElGamalMultiRecipientPublicKey(Collections.singletonList(identity));
		final ControlComponentShufflePayload controlComponentShufflePayload = new ControlComponentShufflePayload(electionEventId, ballotBoxId, encryptionGroup,
				verifiableDecryptions, verifiableShuffle, dummyKey, dummyKey, dummyKey, nodeId);
		LOGGER.info("Control component shuffle payload retrieved. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

		return new MixDecryptServiceOutput(mixnetInitialPayload, controlComponentShufflePayload);
	}

	record MixDecryptServiceOutput(ControlComponentBallotBoxPayload controlComponentBallotBoxPayload, ControlComponentShufflePayload controlComponentShufflePayload) {

		MixDecryptServiceOutput(final ControlComponentBallotBoxPayload controlComponentBallotBoxPayload,
				final ControlComponentShufflePayload controlComponentShufflePayload) {
			this.controlComponentBallotBoxPayload = checkNotNull(controlComponentBallotBoxPayload);
			this.controlComponentShufflePayload = checkNotNull(controlComponentShufflePayload);
		}

	}

}
