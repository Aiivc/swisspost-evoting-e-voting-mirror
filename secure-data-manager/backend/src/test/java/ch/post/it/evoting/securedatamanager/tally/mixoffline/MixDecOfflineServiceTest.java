/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.mixnet.MixnetService;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofService;

class MixDecOfflineServiceTest {

	private static final RandomService RANDOM_SERVICE = new RandomService();
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final int ID_LENGTH = 32;
	private static final GqGroup GQ_GROUP = GroupTestData.getLargeGqGroup();
	private static MixDecOfflineService mixDecOfflineService;

	private String electionEventId;
	private String ballotBoxId;
	private int numberOfAllowedWriteInsPlusOne;
	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> partiallyDecryptedVotes;
	private ImmutableList<char[]> electoralBoardMembersPasswords;

	@BeforeAll
	static void setupAll() {
		mixDecOfflineService = new MixDecOfflineService(new MixnetService(), new ZeroKnowledgeProofService(), HashService.getInstance());
	}

	@BeforeEach
	void setup() {
		electionEventId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		ballotBoxId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		numberOfAllowedWriteInsPlusOne = RANDOM.nextInt(5) + 1;
		final int n = RANDOM.nextInt(4) + 2;
		final int delta = numberOfAllowedWriteInsPlusOne + RANDOM.nextInt(3);
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(GQ_GROUP);
		partiallyDecryptedVotes = elGamalGenerator.genRandomCiphertextVector(n, numberOfAllowedWriteInsPlusOne);
		electoralBoardMembersPasswords = Stream.of("Password_EB1_2".toCharArray(), "Password_EB2_2".toCharArray())
				.collect(ImmutableList.toImmutableList());
	}

	@Test
	@DisplayName("mixDecOffline with null arguments throws a NullPointerException")
	void mixDecOfflineWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(null, ballotBoxId, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardMembersPasswords));
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, null, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardMembersPasswords));
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, null,
						electoralBoardMembersPasswords));
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						null));
	}

	@Test
	@DisplayName("mixDecOffline with an invalid electionEventId throws a FailedValidationException")
	void mixDecOfflineWithElectionEventIdNotUUIDThrows() {
		final String nonUUIDElectionEventId = "no UUID";
		assertThrows(FailedValidationException.class,
				() -> mixDecOfflineService.mixDecOffline(nonUUIDElectionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardMembersPasswords));
	}

	@Test
	@DisplayName("mixDecOffline with an invalid ballotBoxId throws a FailedValidationException")
	void mixDecOfflineWithBallotBoxIdNotUUIDThrows() {
		final String nonUUIDBallotBoxId = "no UUID";
		assertThrows(FailedValidationException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, nonUUIDBallotBoxId, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardMembersPasswords));
	}

	@Test
	@DisplayName("mixDecOffline with number of write-ins + 1 less than 1 throws an IllegalArgumentException")
	void mixDecOfflineWithTooSmallNumberOfAllowedWriteInsPlusOneThrows() {
		final int tooSmallNumberOfWriteInsPlusOne = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, tooSmallNumberOfWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardMembersPasswords));
		assertEquals(String.format("The number of allowed write-ins + 1 must be strictly greater than 0. [delta_hat: %s]",
				tooSmallNumberOfWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mixDecOffline with too few partially decrypted votes throws an IllegalArgumentException")
	void mixDecOfflineWithTooFewPartiallyDecryptedVotesThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> tooFewPartiallyDecryptedVotes = new ElGamalGenerator(
				GQ_GROUP).genRandomCiphertextVector(1,
				partiallyDecryptedVotes.getElementSize());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, tooFewPartiallyDecryptedVotes,
						electoralBoardMembersPasswords));
		assertEquals(String.format("There must be at least 2 partially decrypted votes. [N_c_hat: %s]", tooFewPartiallyDecryptedVotes.size()),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mixDecOffline with number of allowed write-ins + 1 different from number of elements of the partially decrypted votes throws an IllegalArgumentException")
	void mixDecOfflineWithPartiallyDecryptedVotesIncorrectNumberOfElementsThrows() {
		final int biggerNumberOfAllowedWriteInsPlusOne = numberOfAllowedWriteInsPlusOne + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, biggerNumberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardMembersPasswords));
		assertEquals(String.format(
				"The number of elements in the partially decrypted votes must correspond to the number of allowed write-ins + 1. [l: %s, delta_hat: %s]",
				partiallyDecryptedVotes.getElementSize(), biggerNumberOfAllowedWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mixDecOffline with valid inputs does not throw")
	void mixDecOfflineWithValidParametersDoesNotThrow() {
		final MixDecOfflineOutput mixDecOfflineOutput = mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId,
				numberOfAllowedWriteInsPlusOne,
				partiallyDecryptedVotes,
				electoralBoardMembersPasswords);
		assertEquals(numberOfAllowedWriteInsPlusOne, mixDecOfflineOutput.getVerifiableShuffle().getShuffledCiphertexts().getElementSize());
		assertEquals(partiallyDecryptedVotes.size(), mixDecOfflineOutput.getVerifiableShuffle().getShuffledCiphertexts().size());
		assertEquals(numberOfAllowedWriteInsPlusOne, mixDecOfflineOutput.getVerifiablePlaintextDecryption().getDecryptedVotes().getElementSize());
		assertEquals(partiallyDecryptedVotes.size(), mixDecOfflineOutput.getVerifiablePlaintextDecryption().getDecryptedVotes().size());
	}
}