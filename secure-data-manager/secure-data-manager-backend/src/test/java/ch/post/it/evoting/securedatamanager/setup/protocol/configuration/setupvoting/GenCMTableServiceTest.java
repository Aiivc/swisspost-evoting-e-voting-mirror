/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory.createElGamal;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory.createBase64;
import static ch.post.it.evoting.cryptoprimitives.symmetric.SymmetricFactory.createSymmetric;
import static ch.post.it.evoting.cryptoprimitives.utils.KeyDerivationFactory.createKeyDerivation;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedNodeLongReturnCodeSharesChunk;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedSingleNodeLongReturnCodeSharesChunk;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@DisplayName("genCMTable called with")
class GenCMTableServiceTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final ElectionEventService electionEventService = mock(ElectionEventService.class);
	private static GenCMTableService genCMTableService;
	private static String electionEventId;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static ImmutableList<String> correctnessInformation;
	private static ElGamalMultiRecipientPrivateKey setupSecretKey;
	private static EncryptedNodeLongReturnCodeSharesChunk.Builder encryptedNodeLongReturnCodeSharesChunkBuilder;
	private static EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk;
	private static CombineEncLongCodeSharesOutput combineEncLongCodeSharesOutput;
	private static VerificationCardSetContext verificationCardSetContext;

	@BeforeAll
	static void setUpAll() {
		final ElGamal elGamal = createElGamal();
		final GenCMTableAlgorithm genCMTableAlgorithm = new GenCMTableAlgorithm(createHash(), createBase64(), random, elGamal, createSymmetric(),
				createKeyDerivation());
		genCMTableService = new GenCMTableService(genCMTableAlgorithm);

		final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		electionEventId = electionEventContext.electionEventId();

		verificationCardSetContext = electionEventContext.verificationCardSetContexts().get(0);
		final PrimesMappingTable primesMappingTable = verificationCardSetContext.getPrimesMappingTable();
		correctnessInformation = new PrimesMappingTableAlgorithms().getCorrectnessInformation(primesMappingTable, ImmutableList.emptyList());

		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		final int numberOfVotingOptions = verificationCardSetContext.getPrimesMappingTable().getNumberOfVotingOptions();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector = GroupVector.of(
				elGamal.neutralElement(numberOfVotingOptions, encryptionGroup),
				elGamal.neutralElement(numberOfVotingOptions, encryptionGroup),
				elGamal.neutralElement(numberOfVotingOptions, encryptionGroup),
				elGamal.neutralElement(numberOfVotingOptions, encryptionGroup)
		);
		final GroupVector<GqElement, GqGroup> preVoteCastReturnCodesVector = GroupVector.of(encryptionGroup.getGenerator(),
				encryptionGroup.getGenerator(),
				encryptionGroup.getGenerator(), encryptionGroup.getGenerator());
		final ImmutableList<String> longVoteCastReturnCodesAllowList = ImmutableList.of("lVCC1", "lVCC2", "lVCC3", "lVCC4");
		combineEncLongCodeSharesOutput = new CombineEncLongCodeSharesOutput.Builder()
				.setEncryptedPreChoiceReturnCodesVector(encryptedPreChoiceReturnCodesVector)
				.setPreVoteCastReturnCodesVector(preVoteCastReturnCodesVector)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
				.build();

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		setupSecretKey = elGamalGenerator.genRandomKeyPair(electionEventContext.maximumNumberOfVotingOptions()).getPrivateKey();
	}

	@BeforeEach
	void setUp() {
		final String verificationCardSetId = verificationCardSetContext.getVerificationCardSetId();
		final GqGroup encryptionGroup = verificationCardSetContext.getPrimesMappingTable().getEncryptionGroup();
		final int numberOfVotingOptions = verificationCardSetContext.getPrimesMappingTable().getNumberOfVotingOptions();
		final ImmutableList<ControlComponentCodeSharesPayload> controlComponentCodeSharesPayloads = new ControlComponentCodeSharesPayloadGenerator(
				encryptionGroup).generate(electionEventId, verificationCardSetId, 1, numberOfVotingOptions);
		final int chunkId = controlComponentCodeSharesPayloads.get(0).getChunkId();
		final ImmutableList<String> verificationCardIds = controlComponentCodeSharesPayloads.get(0).getControlComponentCodeShares().stream()
				.map(ControlComponentCodeShare::verificationCardId)
				.collect(toImmutableList());
		final ImmutableList<EncryptedSingleNodeLongReturnCodeSharesChunk> nodeReturnCodesValues = controlComponentCodeSharesPayloads.stream()
				.map(payload -> {
					final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedConfirmationKeys = payload.getControlComponentCodeShares()
							.stream()
							.map(ControlComponentCodeShare::exponentiatedEncryptedConfirmationKey)
							.collect(toImmutableList());
					final ImmutableList<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedPartialChoiceReturnCodes = payload.getControlComponentCodeShares()
							.stream()
							.map(ControlComponentCodeShare::exponentiatedEncryptedPartialChoiceReturnCodes)
							.collect(toImmutableList());
					return new EncryptedSingleNodeLongReturnCodeSharesChunk.Builder()
							.setNodeId(payload.getNodeId())
							.setChunkId(payload.getChunkId())
							.setVerificationCardIds(verificationCardIds)
							.setExponentiatedEncryptedConfirmationKeys(exponentiatedEncryptedConfirmationKeys)
							.setExponentiatedEncryptedPartialChoiceReturnCodes(exponentiatedEncryptedPartialChoiceReturnCodes)
							.build();
				})
				.collect(toImmutableList());
		encryptedNodeLongReturnCodeSharesChunkBuilder = new EncryptedNodeLongReturnCodeSharesChunk.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardIds(verificationCardIds)
				.setChunkId(chunkId)
				.setNodeReturnCodesValues(nodeReturnCodesValues);
		encryptedNodeLongReturnCodeSharesChunk = encryptedNodeLongReturnCodeSharesChunkBuilder.build();

		when(electionEventService.exists(electionEventId)).thenReturn(true);
	}

	private static Stream<Arguments> provideNullParameters() {
		return Stream.of(
				Arguments.of(null, correctnessInformation, setupSecretKey, encryptedNodeLongReturnCodeSharesChunk, combineEncLongCodeSharesOutput),
				Arguments.of(electionEventContextPayload, null, setupSecretKey, encryptedNodeLongReturnCodeSharesChunk,
						combineEncLongCodeSharesOutput),
				Arguments.of(electionEventContextPayload, correctnessInformation, null, encryptedNodeLongReturnCodeSharesChunk,
						combineEncLongCodeSharesOutput),
				Arguments.of(electionEventContextPayload, correctnessInformation, setupSecretKey, null, combineEncLongCodeSharesOutput),
				Arguments.of(electionEventContextPayload, correctnessInformation, setupSecretKey, encryptedNodeLongReturnCodeSharesChunk, null)
		);
	}

	@ParameterizedTest
	@MethodSource("provideNullParameters")
	@DisplayName("null parameters throws NullPointerException")
	void genCMTableWithNullParametersThrows(final ElectionEventContextPayload electionEventContextPayload,
			final ImmutableList<String> correctnessInformation,
			final ElGamalMultiRecipientPrivateKey setupSecretKey, final EncryptedNodeLongReturnCodeSharesChunk encryptedNodeLongReturnCodeSharesChunk,
			final CombineEncLongCodeSharesOutput combineEncLongCodeSharesOutput) {
		assertThrows(NullPointerException.class,
				() -> genCMTableService.genCMTable(electionEventContextPayload, correctnessInformation, setupSecretKey,
						encryptedNodeLongReturnCodeSharesChunk, combineEncLongCodeSharesOutput));
	}

	@Test
	@DisplayName("encrypted node long return code shares chunk of other election event throws IllegalArgumentException")
	void genCMTableWithOtherElectionEventChunkThrows() {
		final String otherElectionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final EncryptedNodeLongReturnCodeSharesChunk nonConsistentChunk = encryptedNodeLongReturnCodeSharesChunkBuilder
				.setElectionEventId(otherElectionEventId)
				.build();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genCMTableService.genCMTable(electionEventContextPayload, correctnessInformation, setupSecretKey,
						nonConsistentChunk, combineEncLongCodeSharesOutput));

		final String expected = String.format(
				"The encrypted node long return code shares chunk does not correspond to the expected election event id. [expected: %s, actual: %s]",
				electionEventId, nonConsistentChunk.getElectionEventId());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("non-matching encryption group between election event context payload and setup secret key throws IllegalArgumentException")
	void genCMTableWithSetupSecretKeyFromAnotherGroupThrows() {
		final ElGamalMultiRecipientPrivateKey anotherSetupSecretKey = mock(ElGamalMultiRecipientPrivateKey.class);
		when(anotherSetupSecretKey.getGroup()).thenReturn(
				GroupTestData.getDifferentZqGroup(new ZqGroup(electionEventContextPayload.getEncryptionGroup().getQ())));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genCMTableService.genCMTable(electionEventContextPayload, correctnessInformation, anotherSetupSecretKey,
						encryptedNodeLongReturnCodeSharesChunk, combineEncLongCodeSharesOutput));

		final String expected = "The encryption group of the election event context payload and the setup secret key must have the same order.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("non-matching encryption group between election event context payload and CombineEncLongCodeShares output throws IllegalArgumentException")
	void genCMTableWithDifferentEncryptionGroupThrows() {
		final GqGroup differentEncryptionGroup = GroupTestData.getDifferentGqGroup(electionEventContextPayload.getEncryptionGroup());

		final  GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> anotherEncryptedPreChoiceReturnCodesVector = mock(GroupVector.class);
		when(anotherEncryptedPreChoiceReturnCodesVector.getGroup()).thenReturn(differentEncryptionGroup);
		final CombineEncLongCodeSharesOutput anotherCombineEncLongCodeSharesOutput = mock(CombineEncLongCodeSharesOutput.class);
		when(anotherCombineEncLongCodeSharesOutput.getEncryptedPreChoiceReturnCodesVector()).thenReturn(anotherEncryptedPreChoiceReturnCodesVector);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genCMTableService.genCMTable(electionEventContextPayload, correctnessInformation, setupSecretKey,
						encryptedNodeLongReturnCodeSharesChunk, anotherCombineEncLongCodeSharesOutput));

		final String expected = "The encryption group of the election event context payload and the CombineEncLongCodeShares algorithm output must be the same.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
