/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration.VerifyCCSchnorrProofsAlgorithm;

/**
 * Tests of GenVerCardSetKeysAlgorithm.
 */
@DisplayName("A GenVerCardSetKeysAlgorithm calling genVerCardSetKeys with")
class GenVerCardSetKeysAlgorithmTest {

	private static final int NODES_NUMBER = NODE_IDS.size();
	private static final int PHI = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String ELECTION_EVENT_ID = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

	private static ElGamalGenerator elGamalGenerator;
	private static ZeroKnowledgeProof zeroKnowledgeProof;
	private static GqGroup gqGroup;
	private static List<ElGamalMultiRecipientKeyPair> ccrjKeyPairs;
	private static GenVerCardSetKeysAlgorithm genVerCardSetKeysAlgorithm;
	private static GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrjPublicKeys;
	private static GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccrjSchnorrProofs;

	@BeforeAll
	static void setup() {
		gqGroup = GroupTestData.getLargeGqGroup();
		elGamalGenerator = new ElGamalGenerator(gqGroup);
		zeroKnowledgeProof = ZeroKnowledgeProofFactory.createZeroKnowledgeProof();

		ccrjKeyPairs = genKeyPairs(PHI);

		ccrjPublicKeys = ccrjKeyPairs.stream()
				.map(ElGamalMultiRecipientKeyPair::getPublicKey)
				.collect(toGroupVector());

		ccrjSchnorrProofs = IntStream.range(0, ccrjKeyPairs.size())
				.mapToObj(j -> {
					final ElGamalMultiRecipientKeyPair ccrjKeyPair = ccrjKeyPairs.get(j);
					final List<String> i_aux = Arrays.asList(ELECTION_EVENT_ID, "GenKeysCCR", integerToString(j + 1));
					return IntStream.range(0, ccrjKeyPair.size())
							.parallel()
							.mapToObj(i -> {
								final ZqElement EL_sk_j_i = ccrjKeyPair.getPrivateKey().get(i);
								final GqElement EL_pk_j_i = ccrjKeyPair.getPublicKey().get(i);
								return zeroKnowledgeProof.genSchnorrProof(EL_sk_j_i, EL_pk_j_i, i_aux);
							}).collect(toGroupVector());
				})
				.collect(toGroupVector());

		genVerCardSetKeysAlgorithm = new GenVerCardSetKeysAlgorithm(ElGamalFactory.createElGamal(),
				new VerifyCCSchnorrProofsAlgorithm(ZeroKnowledgeProofFactory.createZeroKnowledgeProof()));
	}

	@Test
	@DisplayName("valid parameter does not throw")
	void validParamDoesNotThrow() {
		assertDoesNotThrow(() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, ccrjPublicKeys, ccrjSchnorrProofs));
	}

	@Test
	@DisplayName("invalid election event id throws FailedValidationException")
	void invalidElectionEventId() {
		assertThrows(FailedValidationException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, "123", ccrjPublicKeys, ccrjSchnorrProofs));
	}

	@Test
	@DisplayName("null argument throws a NullPointerException")
	void testGenVerCardSetKeysWithNullArgumentThrows() {
		assertThrows(NullPointerException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, null, ccrjSchnorrProofs));
		assertThrows(NullPointerException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, ccrjPublicKeys, null));
	}

	@Test
	@DisplayName("a too short Choice Return Codes encryption public key vector throws")
	void testGenVerCardSetKeysWithTooShortChoiceReturnCodesEncryptionPublicKeysVectorThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooFewPublicKeys = ccrjPublicKeys.subVector(0, NODES_NUMBER - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, tooFewPublicKeys, ccrjSchnorrProofs));
		final String errorMessage = "There must be as many Schnorr proofs as CCRj election public keys.";

		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a too long Choice Return Codes encryption public key vector throws")
	void testGenVerCardSetKeysWithTooLongChoiceReturnCodesEncryptionPublicKeysVectorThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooManyPublicKeys = ccrjPublicKeys.append(ccrjPublicKeys.get(0));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, tooManyPublicKeys, ccrjSchnorrProofs));
		final String errorMessage = "There must be as many Schnorr proofs as CCRj election public keys.";

		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too few Schnorr proofs throws")
	void tooFewSchnorrProofs() {
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> tooFewProofs = ccrjSchnorrProofs.subVector(0, NODES_NUMBER - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, ccrjPublicKeys, tooFewProofs));
		final String errorMessage = "There must be as many Schnorr proofs as CCRj election public keys.";

		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a too few Choice Return Codes encryption public key elements throws")
	void testGenVerCardSetKeysWithTooFewKeyElementsThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooFewElementsPublicKeys = genKeyPairs(1).stream()
				.map(ElGamalMultiRecipientKeyPair::getPublicKey)
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, tooFewElementsPublicKeys, ccrjSchnorrProofs));
		final String expectedErrorMessage = "The size of the CCRj Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.";

		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a too many Choice Return Codes encryption public key elements throws")
	void testGenVerCardSetKeysWithTooManyKeyElementsThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooManyElementsPublicKeys = genKeyPairs(PHI + 1).stream()
				.map(ElGamalMultiRecipientKeyPair::getPublicKey)
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, tooManyElementsPublicKeys, ccrjSchnorrProofs));
		final String expectedErrorMessage = "The size of the CCRj Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.";

		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("Schnorr proofs with too few elements throws")
	void schnorrProofsTooFewElements() {
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> tooFewElementsProofs = IntStream.range(0, ccrjKeyPairs.size())
				.mapToObj(j -> {
					final ElGamalMultiRecipientKeyPair ccrjKeyPair = ccrjKeyPairs.get(j);
					final List<String> i_aux = Arrays.asList(ELECTION_EVENT_ID, "GenKeysCCR", integerToString(j));
					return IntStream.range(0, 2)
							.parallel()
							.mapToObj(i -> {
								final ZqElement EL_sk_j_i = ccrjKeyPair.getPrivateKey().get(i);
								final GqElement EL_pk_j_i = ccrjKeyPair.getPublicKey().get(i);
								return zeroKnowledgeProof.genSchnorrProof(EL_sk_j_i, EL_pk_j_i, i_aux);
							}).collect(toGroupVector());
				})
				.collect(toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, ccrjPublicKeys, tooFewElementsProofs));
		final String expectedErrorMessage = "The size of the CCRj Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.";

		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("public keys and proofs of different groups throws")
	void differentGroupsKeysAndProofs() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherPublicKeys = spy(ccrjPublicKeys);
		when(otherPublicKeys.getGroup()).thenReturn(GroupTestData.getGqGroup());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerCardSetKeysAlgorithm.genVerCardSetKeys(gqGroup, ELECTION_EVENT_ID, otherPublicKeys, ccrjSchnorrProofs));
		final String expectedErrorMessage = "The context and input do not have the same encryption group.";

		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}

	private static List<ElGamalMultiRecipientKeyPair> genKeyPairs(final int keyElementsSize) {
		return IntStream.range(0, NODES_NUMBER)
				.mapToObj(i -> elGamalGenerator.genRandomKeyPair(keyElementsSize))
				.toList();
	}

}
