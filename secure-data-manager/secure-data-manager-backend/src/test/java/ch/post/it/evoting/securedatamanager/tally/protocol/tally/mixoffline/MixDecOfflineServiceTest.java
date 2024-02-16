/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.protocol.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.domain.tally.VerifyMixDecHelper;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.tally.process.decrypt.IdentifierValidationService;

class MixDecOfflineServiceTest extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static String electionEventId;
	private static String ballotId;
	private static String ballotBoxId;
	private static PrimesMappingTable primesMappingTable;
	final List<char[]> ELECTORAL_BOARD_PASSWORDS = List.of("Password_ElectoralBoard1".toCharArray(), "Password_ElectoralBoard2".toCharArray());
	private MixDecOfflineService mixDecOfflineService;
	private ElectionEventService electionEventService;
	private BallotBoxService ballotBoxService;

	@BeforeAll
	static void setUpSuite() {
		electionEventId = genValidUUID();
		ballotId = genValidUUID();
		ballotBoxId = genValidUUID();
		primesMappingTable = genPrimesMappingTable(gqGroup, 1);
	}

	@BeforeEach
	void setUp() {
		final MixDecOfflineAlgorithm mixDecOfflineAlgorithm = mock(MixDecOfflineAlgorithm.class);
		final ElectionEventContextPayloadService electionEventContextPayloadService = mock(ElectionEventContextPayloadService.class);
		electionEventService = mock(ElectionEventService.class);
		ballotBoxService = mock(BallotBoxService.class);

		final IdentifierValidationService identifierValidationService = new IdentifierValidationService(electionEventService, ballotBoxService);
		final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = mock(PrimesMappingTableAlgorithms.class);
		when(primesMappingTableAlgorithms.getDelta(any())).thenReturn(1);

		mixDecOfflineService = new MixDecOfflineService(electionEventContextPayloadService, mixDecOfflineAlgorithm, identifierValidationService,
				primesMappingTableAlgorithms);
	}

	@Test
	void mixDecryptWhenNonExistingElectionEventIdThrowsIllegalArgumentException() {
		final String nonExistingElectionEventId = "0123456789abcdef0123456789abcdef";
		final int N = 2;
		final int l = 5;
		final int nodeId = NODE_IDS.last();

		final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));

		final ControlComponentShufflePayload lastPayload = new ControlComponentShufflePayload(gqGroup, electionEventId, ballotBoxId, nodeId,
				verifiableShuffle, verifiableDecryptions);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(nonExistingElectionEventId, ballotId, ballotBoxId, primesMappingTable, lastPayload,
						ELECTORAL_BOARD_PASSWORDS));

		final String expectedMesage = String.format("The given election event ID does not exist. [electionEventId: %s]", nonExistingElectionEventId);
		assertEquals(expectedMesage, exception.getMessage());
	}

	@Test
	void mixDecryptWhenNonExistingBallotBoxIdThrowsIllegalArgumentException() {
		final String nonExistingBallotBoxId = "0123456789abcdef0123456789abcdef";
		final int N = 2;
		final int l = 5;
		final int nodeId = NODE_IDS.last();

		final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));

		final ControlComponentShufflePayload lastPayload = new ControlComponentShufflePayload(gqGroup, electionEventId, ballotBoxId, nodeId,
				verifiableShuffle, verifiableDecryptions);
		when(electionEventService.exists(electionEventId)).thenReturn(true);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotId, nonExistingBallotBoxId, primesMappingTable, lastPayload,
						ELECTORAL_BOARD_PASSWORDS));

		final String expectedMesage = String.format(
				"The given ballot box ID does not belong to the given election event ID. [ballotBoxId: %s, electionEventId: %s]",
				nonExistingBallotBoxId, electionEventId);
		assertEquals(expectedMesage, exception.getMessage());
	}

	@Test
	void mixDecryptWhenNonExistingBallotIdThrowsIllegalArgumentException() {
		final String nonExistingBallotId = "0123456789abcdef0123456789abcdef";
		final int N = 2;
		final int l = 5;
		final int nodeId = NODE_IDS.last();

		final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));

		final ControlComponentShufflePayload lastPayload = new ControlComponentShufflePayload(gqGroup, electionEventId, ballotBoxId, nodeId,
				verifiableShuffle, verifiableDecryptions);
		when(electionEventService.exists(electionEventId)).thenReturn(true);
		when(ballotBoxService.getBallotBoxesId(electionEventId)).thenReturn(List.of(ballotBoxId));
		when(ballotBoxService.getBallotId(ballotBoxId)).thenReturn(ballotId);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, nonExistingBallotId, ballotBoxId, primesMappingTable, lastPayload,
						ELECTORAL_BOARD_PASSWORDS));

		final String expectedMessage = String.format(
				"The given ballot ID does not belong to the given ballot box ID. [ballotId: %s, ballotBoxId: %s]", nonExistingBallotId, ballotBoxId);
		assertEquals(expectedMessage, exception.getMessage());
	}

	private static String genValidUUID() {
		return random.genRandomString(ID_LENGTH, base16Alphabet).toLowerCase(Locale.ROOT);
	}
}
