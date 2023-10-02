/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.voting.sendvote;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponent.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardStateService;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.utils.KeyDerivation;
import ch.post.it.evoting.cryptoprimitives.utils.KeyDerivationFactory;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

/**
 * Tests of CreateLCCShareAlgorithm.
 */
@DisplayName("CreateLCCShareAlgorithm")
class CreateLCCShareAlgorithmTest extends TestGroupSetup {

	private static final int NODE_ID = 1;
	private static final int PSI = 5;
	private static final int l_ID = 32;
	private static final Hash hash = spy(HashFactory.createHash());
	private static final ZeroKnowledgeProof zeroKnowledgeProof = spy(ZeroKnowledgeProof.class);
	private static final Base64 base64 = BaseEncodingFactory.createBase64();
	private static final VerificationCardStateService verificationCardStateServiceMock = mock(VerificationCardStateService.class);
	private static final KeyDerivation keyDerivation = spy(KeyDerivationFactory.createKeyDerivation());
	private static final int DESIRED_NUMBER_OF_PRIMES = 9;
	private static CreateLCCShareAlgorithm createLCCShareAlgorithm;
	final GqGroup largeGqGroup = GroupTestData.getLargeGqGroup();

	final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(largeGqGroup,
			DESIRED_NUMBER_OF_PRIMES);

	@BeforeAll
	static void setUpAll() {
		createLCCShareAlgorithm = new CreateLCCShareAlgorithm(keyDerivation, hash, zeroKnowledgeProof, base64,
				verificationCardStateServiceMock);
	}

	@Nested
	@DisplayName("calling createLCCShare with")
	class CreateLCCShareTest {

		private String verificationCardId;
		private CreateLCCShareContext context;
		private CreateLCCShareInput input;

		@BeforeEach
		void setUp() {
			boolean allDistinct;
			GroupVector<GqElement, GqGroup> partialChoiceReturnCodes;
			do {
				partialChoiceReturnCodes = gqGroupGenerator.genRandomGqElementVector(PSI);
				allDistinct = partialChoiceReturnCodes.stream()
						.allMatch(ConcurrentHashMap.newKeySet()::add);
			}
			while (!allDistinct);

			final String electionEventId = RandomFactory.createRandom().genRandomBase16String(l_ID).toLowerCase(Locale.ENGLISH);
			final String verificationCardSetId = RandomFactory.createRandom().genRandomBase16String(l_ID).toLowerCase(Locale.ENGLISH);
			verificationCardId = RandomFactory.createRandom().genRandomBase16String(l_ID).toLowerCase(Locale.ENGLISH);

			final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
			final ZqGroup zqGroup = ZqGroup.sameOrderAs(gqGroup);
			final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
			final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
			final ZqElement ccrjReturnCodesGenerationSecretKey = zqGroupGenerator.genRandomZqElementMember();

			final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
					gqGroup, 6);

			final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(
					List.of(new PrimesMappingTableEntry("actualVotingOption", smallPrimeGroupMembers.get(0), "semantic",
									"correctnessInformation"),

							new PrimesMappingTableEntry("actualVotingOption2", smallPrimeGroupMembers.get(1), "semantic2",
									"correctnessInformation2"),

							new PrimesMappingTableEntry("actualVotingOption3", smallPrimeGroupMembers.get(2), "semantic3",
									"correctnessInformation3"),

							new PrimesMappingTableEntry("actualVotingOption4", smallPrimeGroupMembers.get(3), "semantic4",
									"correctnessInformation4"),

							new PrimesMappingTableEntry("actualVotingOption5", smallPrimeGroupMembers.get(4), "semantic5",
									"correctnessInformation5"),

							new PrimesMappingTableEntry("actualVotingOption6", smallPrimeGroupMembers.get(5), "semantic6",
									"correctnessInformation6")
					));

			final List<String> ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0), primesMappingTable.getCiVotingOptions().get(0),
					primesMappingTable.getCiVotingOptions().get(0), primesMappingTable.getCiVotingOptions().get(0),
					primesMappingTable.getCiVotingOptions().get(0));
			doReturn(new byte[] { 0x4 }).when(hash).recursiveHash(any());
			final List<String> allowList = partialChoiceReturnCodes.stream()
					.map(pCC_id_i -> hash.hashAndSquare(pCC_id_i.getValue(), gqGroup))
					.map(hpCC_id_i -> hash.recursiveHash(hpCC_id_i, HashableString.from(verificationCardId), HashableString.from(electionEventId)))
					.map(base64::base64Encode)
					.toList();

			boolean otherAllDistinct;
			GroupVector<GqElement, GqGroup> otherPartialChoiceReturnCodes;
			do {
				otherPartialChoiceReturnCodes = gqGroupGenerator.genRandomGqElementVector(PSI);
				otherAllDistinct = otherPartialChoiceReturnCodes.stream()
						.allMatch(ConcurrentHashMap.newKeySet()::add);
			}
			while (!otherAllDistinct);

			final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity.Builder()
					.setBallotBoxId("07235ED7B74AD7CD0B4B2D4DBF76EBD1")
					.setVerificationCardSetEntity(new VerificationCardSetEntity())
					.setTestBallotBox(true)
					.setNumberOfWriteInsPlusOne(1)
					.setNumberOfVotingCards(1)
					.setGracePeriod(900)
					.setPrimesMappingTable(primesMappingTable)
					.setCiSelections(ciSelections)
					.setListOfWriteInOptions(new byte[] { 5, 17, 31, 43 }).build();

			context = new CreateLCCShareContext(gqGroup, NODE_ID, electionEventId, verificationCardSetId, allowList::contains,
					ballotBoxEntity.getCiSelections());
			input = new CreateLCCShareInput(otherPartialChoiceReturnCodes, ccrjReturnCodesGenerationSecretKey, verificationCardId);

			final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
					zqGroupGenerator.genRandomZqElementMember());
			doReturn(exponentiationProof).when(zeroKnowledgeProof).genExponentiationProof(any(), any(), any(), any());
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParameters() {
			when(verificationCardStateServiceMock.isPartiallyDecrypted(verificationCardId)).thenReturn(true);
			when(verificationCardStateServiceMock.isNotSentVote(verificationCardId)).thenReturn(true);

			final CreateLCCShareOutput output = createLCCShareAlgorithm.createLCCShare(context, input);

			assertEquals(PSI, output.getHashedPartialChoiceReturnCodes().size());
			assertEquals(PSI, output.getLongChoiceReturnCodeShare().size());
			assertTrue(context.encryptionGroup().hasSameOrderAs(output.getExponentiationProof().getGroup()));
			assertTrue(context.encryptionGroup().hasSameOrderAs(output.getVoterChoiceReturnCodeGenerationPublicKey().getGroup()));
		}

		@Test
		@DisplayName("any null parameter throws NullPointerException")
		void nullParameters() {
			assertAll(
					() -> assertThrows(NullPointerException.class, () -> createLCCShareAlgorithm.createLCCShare(null, input)),
					() -> assertThrows(NullPointerException.class, () -> createLCCShareAlgorithm.createLCCShare(context, null))
			);
		}

		@Test
		@DisplayName("codes and keys having different group order throws IllegalArgumentException")
		void diffGroupCodesKeys() {
			final ZqElement otherGroupSecretKey = otherZqGroupGenerator.genRandomZqElementMember();
			final GroupVector<GqElement, GqGroup> partialChoiceReturnCodes = input.partialChoiceReturnCodes();

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new CreateLCCShareInput(partialChoiceReturnCodes, otherGroupSecretKey, verificationCardId));
			assertEquals("The partial choice return codes and return codes generation secret key must have the same group order.",
					exception.getMessage());
		}

		@Test
		@DisplayName("partial codes not all distinct throws IllegalArgumentException")
		void notDistinctCodes() {
			final GroupVector<GqElement, GqGroup> notDistinctCodes = GroupVector.from(input.partialChoiceReturnCodes())
					.append(input.partialChoiceReturnCodes().get(0));
			final ZqElement ccrjReturnCodesGenerationSecretKey = input.ccrjReturnCodesGenerationSecretKey();

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new CreateLCCShareInput(notDistinctCodes, ccrjReturnCodesGenerationSecretKey, verificationCardId));
			assertEquals("All pCC must be distinct.", exception.getMessage());
		}

		@Test
		@DisplayName("not yet partially decrypted codes throws IllegalArgumentException")
		void didNotYetPartiallyDecrypt() {
			when(verificationCardStateServiceMock.isPartiallyDecrypted(verificationCardId)).thenReturn(false);
			when(verificationCardStateServiceMock.isNotSentVote(verificationCardId)).thenReturn(true);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> createLCCShareAlgorithm.createLCCShare(context, input));
			assertEquals(
					String.format("The partial Choice Return Codes have not yet been partially decrypted. [vc_id: %s].",
							verificationCardId), exception.getMessage());
		}

		@Test
		@DisplayName("long choice return codes share already generated throws IllegalArgumentException")
		void alreadyGeneratedLongChoiceReturnCodesShare() {
			when(verificationCardStateServiceMock.isPartiallyDecrypted(verificationCardId)).thenReturn(true);
			when(verificationCardStateServiceMock.isNotSentVote(verificationCardId)).thenReturn(false);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> createLCCShareAlgorithm.createLCCShare(context, input));
			assertEquals(
					String.format("The CCR_j already generated the long Choice Return Code share in a previous attempt. [vc_id: %s].",
							verificationCardId), exception.getMessage());
		}

		@Test
		@DisplayName("partial choice return code not in allow list throws IllegalArgumentException")
		void pccNotInAllowList() {
			when(verificationCardStateServiceMock.isPartiallyDecrypted(verificationCardId)).thenReturn(true);
			when(verificationCardStateServiceMock.isNotSentVote(verificationCardId)).thenReturn(true);

			final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(
					List.of(new PrimesMappingTableEntry("actualVotingOption", smallPrimeGroupMembers.get(0), "semantic",
									"correctnessInformation"),

							new PrimesMappingTableEntry("actualVotingOption2", smallPrimeGroupMembers.get(1), "semantic2",
									"correctnessInformation2"),

							new PrimesMappingTableEntry("actualVotingOption3", smallPrimeGroupMembers.get(2), "semantic3",
									"correctnessInformation3"),

							new PrimesMappingTableEntry("actualVotingOption4", smallPrimeGroupMembers.get(3), "semantic4",
									"correctnessInformation4"),

							new PrimesMappingTableEntry("actualVotingOption5", smallPrimeGroupMembers.get(4), "semantic5",
									"correctnessInformation5"),

							new PrimesMappingTableEntry("actualVotingOption6", smallPrimeGroupMembers.get(5), "semantic6",
									"correctnessInformation6")
					));

			final List<String> ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0), primesMappingTable.getCiVotingOptions().get(0),
					primesMappingTable.getCiVotingOptions().get(0), primesMappingTable.getCiVotingOptions().get(0),
					primesMappingTable.getCiVotingOptions().get(0));

			final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity.Builder()
					.setBallotBoxId("07235ED7B74AD7CD0B4B2D4DBF76EBD1")
					.setVerificationCardSetEntity(new VerificationCardSetEntity())
					.setTestBallotBox(true).setNumberOfWriteInsPlusOne(1)
					.setNumberOfVotingCards(1)
					.setGracePeriod(900)
					.setPrimesMappingTable(primesMappingTable)
					.setCiSelections(ciSelections)
					.setListOfWriteInOptions(new byte[] { 5, 17, 31, 43 }).build();

			final CreateLCCShareContext otherContext = new CreateLCCShareContext(context.encryptionGroup(), context.nodeId(),
					context.electionEventId(), context.verificationCardSetId(), partialChoiceCode -> false, ballotBoxEntity.getCiSelections());
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> createLCCShareAlgorithm.createLCCShare(otherContext, input));
			assertEquals("The partial Choice Return Codes allow list does not contain the partial Choice Return Code.", exception.getMessage());
		}
	}

}
