/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.generators.ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator;

@DisplayName("An ExtractedPartiallyDecryptedPCC constructed with")
class ExtractedPartiallyDecryptedPCCTest {

	private GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> exponentiatedGammas;
	private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> exponentiationProofs;

	@BeforeEach
	void setup() {
		final ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator generator = new ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator();
		final ExtractedPartiallyDecryptedPCC extractedPartiallyDecryptedPCC = generator.generateExtractedConfirmedVerificationCard()
				.partiallyDecryptedPCC();

		exponentiatedGammas = extractedPartiallyDecryptedPCC.exponentiatedGammas();
		exponentiationProofs = extractedPartiallyDecryptedPCC.exponentiationProofs();
	}

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> new ExtractedPartiallyDecryptedPCC(null, exponentiationProofs));
		assertThrows(NullPointerException.class, () -> new ExtractedPartiallyDecryptedPCC(exponentiatedGammas, null));
	}

	@Test
	@DisplayName("an invalid exponentiated gammas size throws IllegalArgumentException")
	void constructWithInvalidExponentiatedGammasSizeThrows() {
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> invalidSizeExponentiatedGammas = exponentiatedGammas.subVector(1,
				exponentiatedGammas.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedPartiallyDecryptedPCC(invalidSizeExponentiatedGammas, exponentiationProofs));

		final String expected = "There must be as many exponentiated gammas as node ids.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("an invalid exponentiation proofs size throws IllegalArgumentException")
	void constructWithInvalidExponentiationProofsSizeThrows() {
		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> invalidSizeExponentiationProofs = exponentiationProofs.subVector(1,
				exponentiatedGammas.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedPartiallyDecryptedPCC(exponentiatedGammas, invalidSizeExponentiationProofs));

		final String expected = "There must be as many exponentiation proofs as node ids.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("an invalid exponentiated gamma elements size throws IllegalArgumentException")
	void constructWithInvalidExponentiatedGammasElementsSizeThrows() {
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> invalidSizeExponentiatedGammas = exponentiatedGammas.stream()
				.map(elements -> elements.subVector(1, elements.size()))
				.collect(toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedPartiallyDecryptedPCC(invalidSizeExponentiatedGammas, exponentiationProofs));

		final String expected = "The number of exponentiated gammas elements must be equal to the number of exponentiation proofs elements.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different groups throws IllegalArgumentException")
	void constructWithDifferentGroupsThrows() {
		final GqGroupGenerator otherGroupGenerator = new GqGroupGenerator(GroupTestData.getGroupP59());
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> otherGroupExponentiatedGammas = Stream.generate(
						() -> otherGroupGenerator.genRandomGqElementVector(exponentiatedGammas.getElementSize()))
				.limit(exponentiatedGammas.size())
				.collect(toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedPartiallyDecryptedPCC(otherGroupExponentiatedGammas, exponentiationProofs));

		final String expected = "The groups of the CCR's exponentiation gammas and the group of the CCR's exponentation proofs must be of same order.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void constructWithValidArgumentsCreatesInstance() {
		assertDoesNotThrow(() -> new ExtractedPartiallyDecryptedPCC(exponentiatedGammas, exponentiationProofs));
	}
}
