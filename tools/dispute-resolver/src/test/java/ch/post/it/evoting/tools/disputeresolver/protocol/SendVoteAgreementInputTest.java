/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

@DisplayName("SendVoteAgreementInput with")
class SendVoteAgreementInputTest extends TestGroupSetup {

	private static GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements;
	private static GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs;
	private static ElGamalMultiRecipientCiphertext encryptedVote;
	private static ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
	private static ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;

	private SendVoteAgreementInput.Builder inputBuilder;

	@BeforeEach
	void setup() {
		final Random random = RandomFactory.createRandom();
		final int maximumNumberOfSelections = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1;

		ccrExponentiatedGammaElements = gqGroupGenerator.genRandomGqElementMatrix(maximumNumberOfSelections, ControlComponentNode.ids().size())
				.columnStream()
				.collect(GroupVector.toGroupVector());
		ccrExponentiationProofs = ControlComponentNode.ids().stream().map(ignored ->
						Stream.generate(
										() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
												zqGroupGenerator.genRandomZqElementMember()))
								.limit(maximumNumberOfSelections)
								.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());
		encryptedVote = elGamalGenerator.genRandomCiphertext(1);
		exponentiatedEncryptedVote = elGamalGenerator.genRandomCiphertext(1);
		encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(maximumNumberOfSelections);

		inputBuilder = new SendVoteAgreementInput.Builder()
				.setCcrExponentiatedGammaElements(ccrExponentiatedGammaElements)
				.setCcrExponentiationProofs(ccrExponentiationProofs)
				.setEncryptedVote(encryptedVote)
				.setExponentiatedEncryptedVote(exponentiatedEncryptedVote)
				.setEncryptedPartialChoiceReturnCodes(encryptedPartialChoiceReturnCodes);
	}

	@Test
	@DisplayName("valid arguments does not throw.")
	void validArgumentsDoesNotThrow() {
		assertDoesNotThrow(inputBuilder::build);
	}

	private static Stream<Arguments> nullArgumentsProvider() {
		return Stream.of(
				Arguments.of(null, ccrExponentiationProofs, encryptedVote, exponentiatedEncryptedVote,
						encryptedPartialChoiceReturnCodes),
				Arguments.of(ccrExponentiatedGammaElements, null, encryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes),
				Arguments.of(ccrExponentiatedGammaElements, ccrExponentiationProofs, null, exponentiatedEncryptedVote,
						encryptedPartialChoiceReturnCodes),
				Arguments.of(ccrExponentiatedGammaElements, ccrExponentiationProofs, encryptedVote, null, encryptedPartialChoiceReturnCodes),
				Arguments.of(ccrExponentiatedGammaElements, ccrExponentiationProofs, encryptedVote, exponentiatedEncryptedVote, null)
		);
	}

	@ParameterizedTest
	@MethodSource("nullArgumentsProvider")
	@DisplayName("null arguments throws a NullPointerException.")
	void nullArgumentsThrowsNullPointerException(final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> ccrExponentiatedGammaElements,
			final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> ccrExponentiationProofs,
			final ElGamalMultiRecipientCiphertext encryptedVote, final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
			final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes) {

		final SendVoteAgreementInput.Builder inputBuilderWithNull = new SendVoteAgreementInput.Builder()
				.setCcrExponentiatedGammaElements(ccrExponentiatedGammaElements)
				.setCcrExponentiationProofs(ccrExponentiationProofs)
				.setEncryptedVote(encryptedVote)
				.setExponentiatedEncryptedVote(exponentiatedEncryptedVote)
				.setEncryptedPartialChoiceReturnCodes(encryptedPartialChoiceReturnCodes);

		assertThrows(NullPointerException.class, inputBuilderWithNull::build);
	}

	@Test
	@DisplayName("different groups throws an IllegalArgumentException.")
	void differentGroupsThrowsIllegalArgumentException() {
		final ElGamalMultiRecipientCiphertext otherGroupEncryptedVote = otherGroupElGamalGenerator.genRandomCiphertext(1);
		final SendVoteAgreementInput.Builder builder = inputBuilder.setEncryptedVote(otherGroupEncryptedVote);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "All inputs must have the same group.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("different group order throws an IllegalArgumentException.")
	void differentGroupOrderThrowsIllegalArgumentException() {
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> otherGroupOrderCcrExponentiationProofs = ControlComponentNode.ids()
				.stream()
				.map(ignored ->
						Stream.generate(
										() -> new ExponentiationProof(otherZqGroupGenerator.genRandomZqElementMember(),
												otherZqGroupGenerator.genRandomZqElementMember()))
								.limit(ccrExponentiationProofs.getElementSize())
								.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());
		final SendVoteAgreementInput.Builder builder = inputBuilder.setCcrExponentiationProofs(otherGroupOrderCcrExponentiationProofs);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "The CCR's exponentiation proofs' group must have the same order as the encrypted vote's group.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("different size encryptedPartialChoiceReturnCodes throws an IllegalArgumentException.")
	void differentSizesThrowsIllegalArgumentException() {
		final ElGamalMultiRecipientCiphertext otherSizeEncryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(
				ccrExponentiationProofs.getElementSize() + 1);
		final SendVoteAgreementInput.Builder builder = inputBuilder.setEncryptedPartialChoiceReturnCodes(otherSizeEncryptedPartialChoiceReturnCodes);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "The CCR's exponentiated gamma elements, the CCR's exponentiation proofs and the encrypted partial Choice Return Codes must have the same size.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too big maximum number of selections throws an IllegalArgumentException.")
	void tooBigMaximumNumberOfSelectionsThrowsIllegalArgumentException() {
		final int tooBigMaximumNumberOfSelections = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1;
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> anotherCcrExponentiatedGammaElements = gqGroupGenerator.genRandomGqElementMatrix(
						tooBigMaximumNumberOfSelections, ControlComponentNode.ids().size()).columnStream()
				.collect(GroupVector.toGroupVector());
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> anotherCcrExponentiationProofs = ControlComponentNode.ids().stream()
				.map(ignored ->
						Stream.generate(
										() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
												zqGroupGenerator.genRandomZqElementMember()))
								.limit(tooBigMaximumNumberOfSelections)
								.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientCiphertext anotherEncryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(
				tooBigMaximumNumberOfSelections);
		final SendVoteAgreementInput.Builder builder = inputBuilder
				.setCcrExponentiatedGammaElements(anotherCcrExponentiatedGammaElements)
				.setCcrExponentiationProofs(anotherCcrExponentiationProofs)
				.setEncryptedPartialChoiceReturnCodes(anotherEncryptedPartialChoiceReturnCodes);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The size of the CCR's exponentiated gamma elements must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				tooBigMaximumNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too many ccrExponentiatedGammaElements throws an IllegalArgumentException.")
	void tooManyCcrExponentiatedGammaElementsThrowsIllegalArgumentException() {
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> tooManyCcrExponentiatedGammaElements = gqGroupGenerator.genRandomGqElementMatrix(
						ccrExponentiatedGammaElements.getElementSize(), ControlComponentNode.ids().size() + 1).columnStream()
				.collect(GroupVector.toGroupVector());
		final SendVoteAgreementInput.Builder builder = inputBuilder.setCcrExponentiatedGammaElements(tooManyCcrExponentiatedGammaElements);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "There must be as many CCR's exponentiated gamma elements as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too few ccrExponentiatedGammaElements throws an IllegalArgumentException.")
	void tooFewCcrExponentiatedGammaElementsThrowsIllegalArgumentException() {
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> tooFewCcrExponentiatedGammaElements = gqGroupGenerator.genRandomGqElementMatrix(
						ccrExponentiatedGammaElements.getElementSize(), ControlComponentNode.ids().size() - 1).columnStream()
				.collect(GroupVector.toGroupVector());
		final SendVoteAgreementInput.Builder builder = inputBuilder.setCcrExponentiatedGammaElements(tooFewCcrExponentiatedGammaElements);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "There must be as many CCR's exponentiated gamma elements as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too many ccrExponentiationProofs throws an IllegalArgumentException.")
	void tooManyCcrExponentiationProofsThrowsIllegalArgumentException() {
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> tooManyCcrExponentiationProofs = Stream.generate(() ->
						Stream.generate(
										() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
												zqGroupGenerator.genRandomZqElementMember()))
								.limit(ccrExponentiationProofs.getElementSize())
								.collect(GroupVector.toGroupVector()))
				.limit(ControlComponentNode.ids().size() + 1)
				.collect(GroupVector.toGroupVector());
		final SendVoteAgreementInput.Builder builder = inputBuilder.setCcrExponentiationProofs(tooManyCcrExponentiationProofs);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "There must be as many CCR's exponentiation proofs as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too few ccrExponentiationProofs throws an IllegalArgumentException.")
	void tooFewCcrExponentiationProofsThrowsIllegalArgumentException() {
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> tooFewCcrExponentiationProofs = Stream.generate(() ->
						Stream.generate(
										() -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
												zqGroupGenerator.genRandomZqElementMember()))
								.limit(ccrExponentiationProofs.getElementSize())
								.collect(GroupVector.toGroupVector()))
				.limit(ControlComponentNode.ids().size() - 1)
				.collect(GroupVector.toGroupVector());
		final SendVoteAgreementInput.Builder builder = inputBuilder.setCcrExponentiationProofs(tooFewCcrExponentiationProofs);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "There must be as many CCR's exponentiation proofs as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too many encryptedVote throws an IllegalArgumentException.")
	void tooManyEncryptedVoteThrowsIllegalArgumentException() {
		final ElGamalMultiRecipientCiphertext tooManyEncryptedVote = elGamalGenerator.genRandomCiphertext(MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2);
		final SendVoteAgreementInput.Builder builder = inputBuilder.setEncryptedVote(tooManyEncryptedVote);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The size of the encrypted vote must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				tooManyEncryptedVote.size(), MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too many exponentiatedEncryptedVote throws an IllegalArgumentException.")
	void tooManyExponentiatedEncryptedVoteThrowsIllegalArgumentException() {
		final ElGamalMultiRecipientCiphertext tooManyExponentiatedEncryptedVote = elGamalGenerator.genRandomCiphertext(2);
		final SendVoteAgreementInput.Builder builder = inputBuilder.setExponentiatedEncryptedVote(tooManyExponentiatedEncryptedVote);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "The exponentiated encrypted votes must have exactly one phi element.";
		assertEquals(expectedMessage, exception.getMessage());
	}
}
