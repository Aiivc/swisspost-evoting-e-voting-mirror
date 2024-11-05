/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.AuxiliaryInformation;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofFactory;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.SetupComponentPublicKeysPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetHashContextAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;

@DisplayName("SendVoteAgreementAlgorithm with")
class SendVoteAgreementAlgorithmTest {

	private static Random random;
	private static ZeroKnowledgeProof zeroKnowledgeProof;
	private static GetHashContextAlgorithm getHashContextAlgorithm;
	private static int numberOfSelections;
	private static int numberOfWriteInsPlusOne;
	private static int maximumNumberOfSelections;
	private static int maximumNumberOfWriteInsPlusOne;
	private static SendVoteAgreementContext context;
	private static SendVoteAgreementInput inputWithValidProofs;
	private static SendVoteAgreementInput inputWithDummyProofs;
	private static SendVoteAgreementAlgorithm sendVoteAgreementAlgorithm;

	@BeforeAll
	static void setUpAll() {
		random = RandomFactory.createRandom();
		zeroKnowledgeProof = ZeroKnowledgeProofFactory.createZeroKnowledgeProof();
		final Base64 base64 = BaseEncodingFactory.createBase64();
		final Hash hash = HashFactory.createHash();
		final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
		getHashContextAlgorithm = new GetHashContextAlgorithm(base64, hash, primesMappingTableAlgorithms);
		sendVoteAgreementAlgorithm = new SendVoteAgreementAlgorithm(zeroKnowledgeProof, getHashContextAlgorithm);

		// Random integer in range [1, psi_sup - 1]
		maximumNumberOfSelections = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS - 1) + 1;
		// Random integer in range [1, delta_sup - 1]
		maximumNumberOfWriteInsPlusOne = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS) + 1;
		// Random integer in range [1, psi_max]
		numberOfSelections = random.genRandomInteger(maximumNumberOfSelections) + 1;
		// Random integer in range [1, delta_max]
		numberOfWriteInsPlusOne = random.genRandomInteger(maximumNumberOfWriteInsPlusOne) + 1;

		final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		final ImmutableList<ElGamalMultiRecipientKeyPair> ccrChoiceReturnCodesEncryptionKeyPairs = ControlComponentNode.ids().stream()
				.map(j -> elGamalGenerator.genRandomKeyPair(maximumNumberOfSelections))
				.collect(ImmutableList.toImmutableList());
		context = getSendVoteAgreementContext(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, ccrChoiceReturnCodesEncryptionKeyPairs);

		inputWithValidProofs = getSendVoteAgreementInputWithValidProofs(context, numberOfSelections, numberOfWriteInsPlusOne,
				ccrChoiceReturnCodesEncryptionKeyPairs);
		inputWithDummyProofs = getSendVoteAgreementInputWithDummyProofs(context.getEncryptionGroup(), numberOfSelections, numberOfWriteInsPlusOne);
	}

	@Test
	@DisplayName("valid proofs returns true.")
	void validProofsReturnsTrue() {
		assertTrue(() -> sendVoteAgreementAlgorithm.sendVoteAgreement(context, inputWithValidProofs));
	}

	@Test
	@DisplayName("invalid proofs returns false.")
	void invalidProofsReturnsFalse() {
		assertFalse(() -> sendVoteAgreementAlgorithm.sendVoteAgreement(context, inputWithDummyProofs));
	}

	@Test
	@DisplayName("null arguments throws NullPointerException.")
	void nullArgumentsThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> sendVoteAgreementAlgorithm.sendVoteAgreement(null, inputWithDummyProofs)),
				() -> assertThrows(NullPointerException.class, () -> sendVoteAgreementAlgorithm.sendVoteAgreement(context, null))
		);
	}

	@Test
	@DisplayName("different group throws IllegalArgumentException.")
	void differentGroupThrows() {
		final GqGroup otherGroup = GroupTestData.getDifferentGqGroup(context.getEncryptionGroup());
		final SendVoteAgreementInput differentGroupInput = getSendVoteAgreementInputWithDummyProofs(otherGroup, numberOfSelections,
				numberOfWriteInsPlusOne);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> sendVoteAgreementAlgorithm.sendVoteAgreement(context, differentGroupInput));

		final String expectedMessage = "The context and input must have the same group.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("psi strictly greater than psi_max throws IllegalArgumentException.")
	void psiStrictlyGreaterThanPsiMaxThrows() {
		final int psiStrictlyGreaterThanPsiMax = maximumNumberOfSelections + 1;
		final SendVoteAgreementInput psiStrictlyGreaterThanPsiMaxInput = getSendVoteAgreementInputWithDummyProofs(context.getEncryptionGroup(),
				psiStrictlyGreaterThanPsiMax, numberOfWriteInsPlusOne);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> sendVoteAgreementAlgorithm.sendVoteAgreement(context, psiStrictlyGreaterThanPsiMaxInput));

		final String expectedMessage = String.format(
				"The size of each CCR's exponentiated gamma elements must be smaller or equal to the size of the Choice Return Codes encryption public key. [psi: %s, psi_max: %s]",
				psiStrictlyGreaterThanPsiMax, maximumNumberOfSelections);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("delta strictly greater than delta_max throws IllegalArgumentException.")
	void deltaStrictlyGreaterThanDeltaMaxThrows() {
		final int deltaStrictlyGreaterThanDeltaMax = maximumNumberOfWriteInsPlusOne + 1;
		final SendVoteAgreementInput deltaStrictlyGreaterThanDeltaMaxInput = getSendVoteAgreementInputWithDummyProofs(context.getEncryptionGroup(),
				numberOfSelections, deltaStrictlyGreaterThanDeltaMax);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> sendVoteAgreementAlgorithm.sendVoteAgreement(context, deltaStrictlyGreaterThanDeltaMaxInput));

		final String expectedMessage = String.format(
				"The size of the encrypted vote must be smaller or equal to the size of the election public key. [delta: %s, delta_max: %s]",
				deltaStrictlyGreaterThanDeltaMax, maximumNumberOfWriteInsPlusOne);
		assertEquals(expectedMessage, exception.getMessage());
	}

	private static SendVoteAgreementContext getSendVoteAgreementContext(final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne,
			final ImmutableList<ElGamalMultiRecipientKeyPair> ccrChoiceReturnCodesEncryptionKeyPairs) {
		final GqGroup encryptionGroup = ccrChoiceReturnCodesEncryptionKeyPairs.get(0).getGroup();

		final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(encryptionGroup);
		final PrimesMappingTable primesMappingTable = primesMappingTableGenerator.generate(2);

		final SetupComponentPublicKeysPayloadGenerator setupComponentPublicKeysPayloadGenerator = new SetupComponentPublicKeysPayloadGenerator(
				encryptionGroup);
		final SetupComponentPublicKeys setupComponentPublicKeys = setupComponentPublicKeysPayloadGenerator.generate(maximumNumberOfSelections,
				maximumNumberOfWriteInsPlusOne).getSetupComponentPublicKeys();
		final ElGamalMultiRecipientPublicKey electionPublicKey = setupComponentPublicKeys.electionPublicKey();
		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey = setupComponentPublicKeys.choiceReturnCodesEncryptionPublicKey();

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys = ccrChoiceReturnCodesEncryptionKeyPairs.stream()
				.map(ElGamalMultiRecipientKeyPair::getPublicKey)
				.collect(GroupVector.toGroupVector());

		return new SendVoteAgreementContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId)
				.setPrimesMappingTable(primesMappingTable)
				.setElectionPublicKey(electionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey)
				.setCcrChoiceReturnCodesEncryptionKeys(ccrChoiceReturnCodesEncryptionKeys)
				.build();
	}

	private static SendVoteAgreementInput getSendVoteAgreementInputWithDummyProofs(final GqGroup encryptionGroup, final int numberOfSelections,
			final int numberOfWriteInsPlusOne) {
		return getSendVoteAgreementInput(null, encryptionGroup, numberOfSelections, numberOfWriteInsPlusOne, null);
	}

	private static SendVoteAgreementInput getSendVoteAgreementInputWithValidProofs(final SendVoteAgreementContext context,
			final int numberOfSelections,
			final int numberOfWriteInsPlusOne, final ImmutableList<ElGamalMultiRecipientKeyPair> ccrChoiceReturnCodesEncryptionKeyPairs) {
		return getSendVoteAgreementInput(context, context.getEncryptionGroup(), numberOfSelections, numberOfWriteInsPlusOne,
				ccrChoiceReturnCodesEncryptionKeyPairs);
	}

	private static SendVoteAgreementInput getSendVoteAgreementInput(final SendVoteAgreementContext context, final GqGroup encryptionGroup,
			final int numberOfSelections, final int numberOfWriteInsPlusOne,
			final ImmutableList<ElGamalMultiRecipientKeyPair> ccrChoiceReturnCodesEncryptionKeyPairs) {
		final boolean validProofs = !Objects.isNull(context) && !Objects.isNull(ccrChoiceReturnCodesEncryptionKeyPairs);

		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		final ZqGroup zqGroup = validProofs
				? ccrChoiceReturnCodesEncryptionKeyPairs.get(0).getPrivateKey().getGroup()
				: new ZqGroup(encryptionGroup.getQ());
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);

		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = elGamalGenerator.genRandomCiphertext(1);
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfSelections);

		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs = validProofs
				? getValidCcrExponentiationProofs(context, numberOfSelections, ccrChoiceReturnCodesEncryptionKeyPairs, encryptedVote,
				exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes)
				: ControlComponentNode.ids().stream().map(j -> IntStream.range(0, numberOfSelections)
						.mapToObj(i -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
								zqGroupGenerator.genRandomZqElementMember()))
						.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());

		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements = validProofs
				? getValidCcrExponentiatedGammaElements(numberOfSelections, ccrChoiceReturnCodesEncryptionKeyPairs, encryptedPartialChoiceReturnCodes)
				: ControlComponentNode.ids().stream().map(j -> IntStream.range(0, numberOfSelections)
						.mapToObj(i -> gqGroupGenerator.genMember())
						.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());

		return new SendVoteAgreementInput.Builder()
				.setCcrExponentiatedGammaElements(GroupVector.from(ccrExponentiatedGammaElements))
				.setCcrExponentiationProofs(ccrExponentiationProofs)
				.setEncryptedVote(encryptedVote)
				.setExponentiatedEncryptedVote(exponentiatedEncryptedVote)
				.setEncryptedPartialChoiceReturnCodes(encryptedPartialChoiceReturnCodes)
				.build();
	}

	private static GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> getValidCcrExponentiationProofs(
			final SendVoteAgreementContext context,
			final int numberOfSelections, final ImmutableList<ElGamalMultiRecipientKeyPair> ccrChoiceReturnCodesEncryptionKeyPairs,
			final ElGamalMultiRecipientCiphertext encryptedVote, final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
			final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {
		return ControlComponentNode.ids().stream().map(j -> {
			final String hashContext = getHashContextAlgorithm.getHashContext(context.getEncryptionGroup(), context.getElectionEventId(),
					context.getVerificationCardSetId(), context.getPrimesMappingTable(), context.getElectionPublicKey(),
					context.getChoiceReturnCodesEncryptionPublicKey());
			final AuxiliaryInformation auxialiaryInformation = AuxiliaryInformation.from(Streams.concat(
					Stream.of("PartialDecryptPCC", context.getVerificationCardId(), hashContext),
					Stream.of(integerToString(encryptedVote.getGamma().getValue())),
					encryptedVote.getPhis().stream().map(Phi_1_k -> integerToString(Phi_1_k.getValue())),
					Stream.of(integerToString(exponentiatedEncryptedVote.getGamma().getValue()),
							integerToString(exponentiatedEncryptedVote.get(0).getValue())),
					Stream.of(integerToString(encryptedPartialChoiceReturnCodes.getGamma().getValue())),
					encryptedPartialChoiceReturnCodes.getPhis().stream().map(k -> integerToString(k.getValue())),
					Stream.of(integerToString(BigInteger.valueOf(j)))
			).collect(toImmutableList()));

			return IntStream.range(0, numberOfSelections).mapToObj(i -> {
				final ZqElement exponent = ccrChoiceReturnCodesEncryptionKeyPairs.get(j - 1).getPrivateKey().get(i);
				final GqElement exponentiation = encryptedPartialChoiceReturnCodes.getGamma().exponentiate(exponent);
				final GroupVector<GqElement, GqGroup> bases = GroupVector.of(context.getEncryptionGroup().getGenerator(),
						encryptedPartialChoiceReturnCodes.getGamma());
				final GroupVector<GqElement, GqGroup> exponentiations = GroupVector.of(
						ccrChoiceReturnCodesEncryptionKeyPairs.get(j - 1).getPublicKey().get(i), exponentiation);
				return zeroKnowledgeProof.genExponentiationProof(bases, exponent, exponentiations, auxialiaryInformation);
			}).collect(GroupVector.toGroupVector());
		}).collect(GroupVector.toGroupVector());
	}

	private static GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> getValidCcrExponentiatedGammaElements(final int numberOfSelections,
			final ImmutableList<ElGamalMultiRecipientKeyPair> ccrChoiceReturnCodesEncryptionKeyPairs,
			final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {
		return ControlComponentNode.ids().stream()
				.map(j -> IntStream.range(0, numberOfSelections)
						.mapToObj(i -> encryptedPartialChoiceReturnCodes.getGamma()
								.exponentiate(ccrChoiceReturnCodesEncryptionKeyPairs.get(j - 1).getPrivateKey().get(i))
						).collect(GroupVector.toGroupVector())
				).collect(GroupVector.toGroupVector());
	}
}
