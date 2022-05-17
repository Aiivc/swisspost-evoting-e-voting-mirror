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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.MixnetService;
import ch.post.it.evoting.cryptoprimitives.mixnet.MultiExponentiationArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ProductArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.SingleValueProductArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofService;
import ch.post.it.evoting.securedatamanager.tally.mixoffline.NewMixDecOfflineService.MixDecOfflineOutput;

class NewMixDecOfflineServiceTest {

	private static final RandomService RANDOM_SERVICE = new RandomService();
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final int ID_LENGTH = 32;
	private static final GqGroup GQ_GROUP = GroupTestData.getLargeGqGroup();
	private static NewMixDecOfflineService mixDecOfflineService;

	private String electionEventId;
	private String ballotBoxId;
	private int numberOfAllowedWriteInsPlusOne;
	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> partiallyDecryptedVotes;
	private ElGamalMultiRecipientKeyPair electoralBoardKeyPair;

	@BeforeAll
	static void setupAll() {
		mixDecOfflineService = new NewMixDecOfflineService(new MixnetService(), new ZeroKnowledgeProofService());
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
		electoralBoardKeyPair = ElGamalMultiRecipientKeyPair.genKeyPair(GQ_GROUP, delta, RANDOM_SERVICE);
	}

	@Test
	@DisplayName("mixDecOffline with null arguments throws a NullPointerException")
	void mixDecOfflineWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(null, ballotBoxId, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardKeyPair));
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, null, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardKeyPair));
		assertThrows(NullPointerException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, null, electoralBoardKeyPair));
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
						electoralBoardKeyPair));
	}

	@Test
	@DisplayName("mixDecOffline with an invalid ballotBoxId throws a FailedValidationException")
	void mixDecOfflineWithBallotBoxIdNotUUIDThrows() {
		final String nonUUIDBallotBoxId = "no UUID";
		assertThrows(FailedValidationException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, nonUUIDBallotBoxId, numberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardKeyPair));
	}

	@Test
	@DisplayName("mixDecOffline with number of write-ins + 1 less than 1 throws an IllegalArgumentException")
	void mixDecOfflineWithTooSmallNumberOfAllowedWriteInsPlusOneThrows() {
		final int tooSmallNumberOfWriteInsPlusOne = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, tooSmallNumberOfWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardKeyPair));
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
						electoralBoardKeyPair));
		assertEquals(String.format("There must be at least 2 partially decrypted votes. [N_c_hat: %s]", tooFewPartiallyDecryptedVotes.size()),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mixDecOffline with number of allowed write-ins + 1 different from number of elements of the partially decrypted votes throws an IllegalArgumentException")
	void mixDecOfflineWithPartiallyDecryptedVotesIncorrectNumberOfElementsThrows() {
		final int biggerNumberOfAllowedWriteInsPlusOne = numberOfAllowedWriteInsPlusOne + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, biggerNumberOfAllowedWriteInsPlusOne, partiallyDecryptedVotes,
						electoralBoardKeyPair));
		assertEquals(String.format(
				"The number of elements in the partially decrypted votes must correspond to the number of allowed write-ins + 1. [l: %s, delta_hat: %s]",
				partiallyDecryptedVotes.getElementSize(), biggerNumberOfAllowedWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mixDecOffline with partially decrypted votes having too many elements throws an IllegalArgumentException")
	void mixDecOfflineWithPartiallyEncryptedVotesWithTooManyElementsThrows() {
		final int tooBigL = electoralBoardKeyPair.size() + 1;
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> badPartiallyDecryptedVotes = new ElGamalGenerator(
				GQ_GROUP).genRandomCiphertextVector(2, tooBigL);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId, tooBigL, badPartiallyDecryptedVotes,
						electoralBoardKeyPair));
		assertEquals(String.format("The partially decrypted votes must not have more elements than the electoral board keys. [l: %s, delta: %s]",
				badPartiallyDecryptedVotes.getElementSize(), electoralBoardKeyPair.size()), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mixDecOffline with valid inputs does not throw")
	void mixDecOfflineWithValidParametersDoesNotThrow() {
		final MixDecOfflineOutput mixDecOfflineOutput = mixDecOfflineService.mixDecOffline(electionEventId, ballotBoxId,
				numberOfAllowedWriteInsPlusOne,
				partiallyDecryptedVotes,
				electoralBoardKeyPair);
		assertEquals(numberOfAllowedWriteInsPlusOne, mixDecOfflineOutput.getVerifiableShuffle().getShuffledCiphertexts().getElementSize());
		assertEquals(partiallyDecryptedVotes.size(), mixDecOfflineOutput.getVerifiableShuffle().getShuffledCiphertexts().size());
		assertEquals(numberOfAllowedWriteInsPlusOne, mixDecOfflineOutput.getVerifiablePlaintextDecryption().getDecryptedVotes().getElementSize());
		assertEquals(partiallyDecryptedVotes.size(), mixDecOfflineOutput.getVerifiablePlaintextDecryption().getDecryptedVotes().size());
	}

	@Nested
	@DisplayName("Construct MixDecOfflineOutput with")
	class MixDecOfflineOutputTest {

		private GqGroup gqGroup;
		private int N;
		private int l;
		private VerifiableShuffle verifiableShuffle;
		private GroupVector<ElGamalMultiRecipientMessage, GqGroup> decryptedVotes;
		private GroupVector<DecryptionProof, ZqGroup> decryptionProofs;

		@BeforeEach
		void setup() {
			gqGroup = GroupTestData.getGqGroup();
			N = RANDOM.nextInt(5) + 2;
			l = RANDOM.nextInt(3) + 1;
			final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
			verifiableShuffle = createVerifiableShuffle(gqGroup, N, l);
			decryptedVotes = elGamalGenerator.genRandomMessageVector(N, l);
			final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
			decryptionProofs = Stream.generate(() -> zqGroupGenerator.genRandomZqElementVector(l))
					.limit(N)
					.map(z -> new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(), z))
					.collect(GroupVector.toGroupVector());
		}

		@Test
		@DisplayName("null arguments throws a NullPointerException")
		void constructWithNullArgumentsThrows() {
			assertThrows(NullPointerException.class, () -> new MixDecOfflineOutput(null, decryptedVotes, decryptionProofs));
			assertThrows(NullPointerException.class, () -> new MixDecOfflineOutput(verifiableShuffle, null, decryptionProofs));
			assertThrows(NullPointerException.class, () -> new MixDecOfflineOutput(verifiableShuffle, decryptedVotes, null));
		}

		@Test
		@DisplayName("the verifiable shuffle having a different group than the decrypted votes throws an IllegalArgumentException")
		void constructWithVerifiableShuffleDifferentGroupThrows() {
			final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
			final VerifiableShuffle otherVerifiableShuffle = createVerifiableShuffle(otherGqGroup, N, l);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new MixDecOfflineOutput(otherVerifiableShuffle, decryptedVotes, decryptionProofs));
			assertEquals("The shuffled votes must have the same group as the decrypted votes.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("the decrypted votes having a different group order than the decryption proofs throws an IllegalArgumentException")
		void constructWithDecryptedVotesDifferentGroupOrderThanDecryptionProofsThrows() {
			final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
			final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(otherGqGroup));
			final GroupVector<DecryptionProof, ZqGroup> otherDecryptionProofs = Stream.generate(() -> zqGroupGenerator.genRandomZqElementVector(l))
					.limit(N)
					.map(z -> new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(), z))
					.collect(GroupVector.toGroupVector());
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new MixDecOfflineOutput(verifiableShuffle, decryptedVotes, otherDecryptionProofs));
			assertEquals("The decrypted votes and the decryption proofs must have the same group order.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("the shuffled votes and the decrypted votes having a different vector size throws an IllegalArgumentException")
		void constructWithShuffledVotesDifferentVectorSizeDecryptedVotesThrows() {
			final VerifiableShuffle bigVerifiableShuffle = createVerifiableShuffle(gqGroup, N + 1, l);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new MixDecOfflineOutput(bigVerifiableShuffle, decryptedVotes, decryptionProofs));
			assertEquals("The shuffled votes and the decrypted votes must have the same vector size.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("the shuffled votes and the decrapted votes having a different element size throws an IllegalArgumentException")
		void constructWithShuffledVotesDifferentElementSizeDecryptedotesThrows() {
			final VerifiableShuffle longVerifiableShuffle = createVerifiableShuffle(gqGroup, N, l + 1);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new MixDecOfflineOutput(longVerifiableShuffle, decryptedVotes, decryptionProofs));
			assertEquals("The shuffled votes and the decrypted votes must have the same element size.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("the decrypted votes and the decryption proofs having a different vector size throws an IllegalArgumentException")
		void constructWithDecryptedVotesDifferentVectorSizeDecryptionProofsThrows() {
			final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
			final GroupVector<DecryptionProof, ZqGroup> bigDecryptionProofs = Stream.generate(() -> zqGroupGenerator.genRandomZqElementVector(l))
					.limit(N + 1)
					.map(z -> new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(), z))
					.collect(GroupVector.toGroupVector());
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new MixDecOfflineOutput(verifiableShuffle, decryptedVotes, bigDecryptionProofs));
			assertEquals("The decrypted votes and the decryption proofs must have the same vector size.",
					Throwables.getRootCause(exception).getMessage());
		}

		private VerifiableShuffle createVerifiableShuffle(final GqGroup gqGroup, final int N, final int l) {
			final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> shuffledVotes = elGamalGenerator.genRandomCiphertextVector(N, l);
			final ShuffleArgument shuffleArgument = createShuffleArgument(gqGroup, N, l);
			return new VerifiableShuffle(shuffledVotes, shuffleArgument);
		}

		private ShuffleArgument createShuffleArgument(final GqGroup gqGroup, final int N, final int l) {
			final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
			final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
			final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);

			// N = m*n
			final GqElement randomGqElement = gqGroupGenerator.genMember();
			final ZqElement randomZqElement = zqGroupGenerator.genRandomZqElementMember();
			final GroupVector<ZqElement, ZqGroup> randomZqElementVector = zqGroupGenerator.genRandomZqElementVector(N);

			// SingleValueProductArgument.
			final SingleValueProductArgument singleValueProductArgument = new SingleValueProductArgument.Builder()
					.with_c_d(randomGqElement)
					.with_c_delta(randomGqElement)
					.with_c_Delta(randomGqElement)
					.with_a_tilde(randomZqElementVector)
					.with_b_tilde(randomZqElementVector)
					.with_r_tilde(randomZqElement)
					.with_s_tilde(randomZqElement)
					.build();

			// ProductArgument.
			final ProductArgument productArgument = new ProductArgument(singleValueProductArgument);

			// MultiExponentiationArgument
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> randomEVector = elGamalGenerator.genRandomCiphertextVector(2, l);
			final GroupVector<GqElement, GqGroup> randomCBVector = gqGroupGenerator.genRandomGqElementVector(2);
			final MultiExponentiationArgument multiExponentiationArgument = new MultiExponentiationArgument.Builder()
					.with_c_A_0(randomGqElement)
					.with_c_B(randomCBVector)
					.with_E(randomEVector)
					.with_a(randomZqElementVector)
					.with_r(randomZqElement)
					.with_b(randomZqElement)
					.with_s(randomZqElement)
					.with_tau(randomZqElement)
					.build();

			// ShuffleArgument.
			return new ShuffleArgument.Builder()
					.with_c_A(GroupVector.of(randomGqElement)) // m = 1
					.with_c_B(GroupVector.of(randomGqElement))
					.with_productArgument(productArgument)
					.with_multiExponentiationArgument(multiExponentiationArgument)
					.build();
		}
	}
}