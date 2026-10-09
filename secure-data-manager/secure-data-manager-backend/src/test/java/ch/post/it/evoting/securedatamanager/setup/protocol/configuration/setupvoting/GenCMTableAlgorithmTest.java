/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;

import java.math.BigInteger;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.internal.math.TestRandomService;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.symmetric.Symmetric;
import ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.utils.KeyDerivation;
import ch.post.it.evoting.cryptoprimitives.utils.KeyDerivationFactory;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.AbstentionGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.toolbox.BigIntegerExponentiationOptimizer;

@DisplayName("GenCMTableAlgorithm calling genCMTable with")
class GenCMTableAlgorithmTest {
	protected static final TestRandomService randomService = new TestRandomService();
	private static final Random random = RandomFactory.createRandom();
	protected static GqGroup gqGroup;
	protected static GqGroupGenerator gqGroupGenerator;
	protected static ElGamalGenerator elGamalGenerator;
	protected static GqGroup otherGqGroup;
	protected static GqGroupGenerator otherGqGroupGenerator;
	protected static ElGamalGenerator otherGroupElGamalGenerator;
	protected static ZqGroup zqGroup;
	protected static ZqGroupGenerator zqGroupGenerator;
	private static GenCMTableAlgorithm genCMTableAlgorithm;
	private GenCMTableInput genCMTableInput;
	private GenCMTableContext genCMTableContext;

	@BeforeAll
	static void testGroupSetup() {
		gqGroup = GroupTestData.getLargeGqGroup();
		gqGroupGenerator = new GqGroupGenerator(gqGroup);
		elGamalGenerator = new ElGamalGenerator(gqGroup);
		otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		otherGqGroupGenerator = new GqGroupGenerator(otherGqGroup);
		otherGroupElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		zqGroup = ZqGroup.sameOrderAs(gqGroup);
		zqGroupGenerator = new ZqGroupGenerator(zqGroup);
	}

	@BeforeAll
	static void setUpAll() {
		final Hash hash = HashFactory.createHash();
		final Base64 base64 = BaseEncodingFactory.createBase64();
		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final Symmetric symmetric = SymmetricFactory.createSymmetric();
		final KeyDerivation keyDerivation = KeyDerivationFactory.createKeyDerivation();
		final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
		final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer = new BigIntegerExponentiationOptimizer(
				BigIntegersOptimizations.BlockWidth.MICRO);

		genCMTableAlgorithm = new GenCMTableAlgorithm(hash, base64, random, elGamal, symmetric, keyDerivation, primesMappingTableAlgorithms,
				BigIntegersOptimizations.BlockWidth.MICRO, bigIntegerExponentiationOptimizer);
	}

	@BeforeEach
	void setUp() {
		final int n = randomService.genRandomInteger(1, 5);

		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		final String electionEventId = uuidGenerator.generate();
		final PrimesMappingTable primesMappingTable = new PrimesMappingTableGenerator(gqGroup).generate(n);
		final ImmutableList<CorrectnessInformation> correctnessInformation = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::correctnessInformation)
				.collect(toImmutableList());
		final ImmutableList<Integer> presentationGroupsList = IntStream.range(0, n)
				.mapToObj(i -> 0)
				.collect(toImmutableList());
		final PresentationGroupsVector presentationGroups = new PresentationGroupsVector(presentationGroupsList);
		final ZqGroup zq2 = new ZqGroup(BigInteger.TWO);
		final GroupVector<ZqElement, ZqGroup> abstentionGroupsList = IntStream.range(0, n)
				.mapToObj(i -> ZqElement.create(BigInteger.ZERO, zq2))
				.collect(GroupVector.toGroupVector());
		final AbstentionGroupsVector abstentionGroups = new AbstentionGroupsVector(abstentionGroupsList);
		final int N_e = randomService.genRandomInteger(1, 10);
		final ImmutableList<String> verificationCardIds = IntStream.range(0, N_e)
				.mapToObj(_ -> uuidGenerator.generate())
				.collect(toImmutableList());

		genCMTableContext = new GenCMTableContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardIds(verificationCardIds)
				.setCorrectnessInformation(correctnessInformation)
				.setMaximumNumberOfVotingOptions(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS)
				.setPresentationGroups(presentationGroups)
				.setAbstentionGroups(abstentionGroups)
				.setPrimesMappingTable(primesMappingTable)
				.build();

		final ElGamalMultiRecipientPrivateKey setupSecretKey = new ElGamalMultiRecipientPrivateKey(
				IntStream.range(0, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS)
						.mapToObj(_ -> zqGroupGenerator.genRandomZqElementMember())
						.collect(GroupVector.toGroupVector()));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes = elGamalGenerator.genRandomCiphertextVector(N_e,
				n);
		final GroupVector<GqElement, GqGroup> preVoteCastReturnCodes = gqGroupGenerator.genRandomGqElementVector(N_e);

		genCMTableInput = new GenCMTableInput(setupSecretKey, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes);
	}

	@Test
	@DisplayName("any null parameter throws NullPointerException")
	void anyNullParamThrows() {
		assertThrows(NullPointerException.class, () -> genCMTableAlgorithm.genCMTable(null, genCMTableInput));
		assertThrows(NullPointerException.class, () -> genCMTableAlgorithm.genCMTable(genCMTableContext, null));
	}

	@Test
	@DisplayName("inconsistent group throws IllegalArgumentException")
	void inconsistentGroupThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherEncryptedPreChoiceReturnCodes = otherGroupElGamalGenerator.genRandomCiphertextVector(
				genCMTableInput.encryptedPreChoiceReturnCodes().size(), genCMTableInput.encryptedPreChoiceReturnCodes().getElementSize());
		final GroupVector<GqElement, GqGroup> otherPreVoteCastReturnCodes = otherGqGroupGenerator.genRandomGqElementVector(
				genCMTableInput.preVoteCastReturnCodes().size());
		final GenCMTableInput otherGenCMTableInput = new GenCMTableInput(genCMTableInput.setupSecretKey(), otherEncryptedPreChoiceReturnCodes,
				otherPreVoteCastReturnCodes);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genCMTableAlgorithm.genCMTable(genCMTableContext, otherGenCMTableInput));
		assertEquals("The context and input must have the same group.", exception.getMessage());
	}

	@Test
	@DisplayName("too many pre-Choice Return Codes throws IllegalArgumentException")
	void tooManyChoiceReturnCodesThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherEncryptedPreChoiceReturnCodes = elGamalGenerator.genRandomCiphertextVector(
				genCMTableInput.encryptedPreChoiceReturnCodes().size(), genCMTableInput.encryptedPreChoiceReturnCodes().getElementSize() + 1);
		final GenCMTableInput otherGenCMTableInput = new GenCMTableInput(genCMTableInput.setupSecretKey(), otherEncryptedPreChoiceReturnCodes,
				genCMTableInput.preVoteCastReturnCodes());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genCMTableAlgorithm.genCMTable(genCMTableContext, otherGenCMTableInput));

		final String expected = String.format(
				"The size of the encrypted pre-Choice Return Code must be equal to the number of voting options. [n: %s]",
				genCMTableContext.getCorrectnessInformation().size());
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParamsDoesNotThrow() {
		assertDoesNotThrow(() -> genCMTableAlgorithm.genCMTable(genCMTableContext, genCMTableInput));
	}

	@Test
	@DisplayName("valid parameters correctly orders the CMTable by keys")
	void genCMTableOrdersCMTable() {
		final ImmutableMap<String, String> cmTable = genCMTableAlgorithm.genCMTable(genCMTableContext, genCMTableInput).returnCodesMappingTable();
		final Set<Map.Entry<String, String>> cmTableEntrySet = cmTable.asMap().entrySet();
		final ImmutableList<String> cmTableKeys = cmTableEntrySet.stream().map(Map.Entry::getKey).collect(toImmutableList());
		final ImmutableList<String> sortedCmTableKeys = cmTableEntrySet.stream().map(Map.Entry::getKey).sorted().collect(toImmutableList());

		assertEquals(sortedCmTableKeys, cmTableKeys);
	}
}
