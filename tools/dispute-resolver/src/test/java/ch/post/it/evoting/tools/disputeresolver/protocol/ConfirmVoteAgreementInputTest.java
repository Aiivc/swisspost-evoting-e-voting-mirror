/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("ConfirmVoteAgreementInput with")
class ConfirmVoteAgreementInputTest {

	private static Random random;
	private static Alphabet base64Alphabet;
	private static ImmutableList<String> ccrHashedLongVoteCastReturnCodeShares;

	@BeforeEach
	void setup() {
		random = RandomFactory.createRandom();
		base64Alphabet = Base64Alphabet.getInstance();

		ccrHashedLongVoteCastReturnCodeShares = ControlComponentNode.ids().stream()
				.map(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());
	}

	@Test
	@DisplayName("valid arguments does not throw.")
	void validArgumentsDoesNotThrow() {
		assertDoesNotThrow(() -> new ConfirmVoteAgreementInput(ccrHashedLongVoteCastReturnCodeShares));
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException.")
	void nullArgumentsThrowsNullPointerException() {
		assertThrows(NullPointerException.class, () -> new ConfirmVoteAgreementInput(null));
	}

	@Test
	@DisplayName("not enough ccrHashedLongVoteCastReturnCodeShares throws an IllegalArgumentException.")
	void notEnoughCcrHashedLongVoteCastReturnCodeSharesThrowsIllegalArgumentException() {
		final ImmutableList<String> notEnoughShares = IntStream.range(0, ControlComponentNode.ids().size() - 1)
				.mapToObj(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ConfirmVoteAgreementInput(notEnoughShares));

		final String expectedMessage = "There must be as many CCR's hashed long Vote Cast Return Code shares as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too many ccrHashedLongVoteCastReturnCodeShares throws an IllegalArgumentException.")
	void tooManyCcrHashedLongVoteCastReturnCodeSharesThrowsIllegalArgumentException() {
		final ImmutableList<String> tooManyShares = IntStream.range(0, ControlComponentNode.ids().size() + 1)
				.mapToObj(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ConfirmVoteAgreementInput(tooManyShares));

		final String expectedMessage = "There must be as many CCR's hashed long Vote Cast Return Code shares as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("wrong size ccrHashedLongVoteCastReturnCodeShares element throws an IllegalArgumentException.")
	void wrongSizeCcrHashedLongVoteCastReturnCodeSharesElementThrowsIllegalArgumentException() {
		final ImmutableList<String> wrongSizeElement = ControlComponentNode.ids().stream()
				.map(j -> random.genRandomString(j == 1 ? BASE64_ENCODED_HASH_OUTPUT_LENGTH + 1 : BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ConfirmVoteAgreementInput(wrongSizeElement));

		final String expectedMessage = String.format(
				"The length of the CCR's hashed long Vote Cast Return Code shares elements must be equal to l_HB64. [l_HB64: %s]",
				BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("not Base64 encoded ccrHashedLongVoteCastReturnCodeShares throws an FailedValidationException.")
	void notBase64EncodedCcrHashedLongVoteCastReturnCodeSharesThrowsFailedValidationException() {
		final String notInBase64Alphabet = "!";
		final ImmutableList<String> notBase64Encoded = ControlComponentNode.ids().stream()
				.map(j -> notInBase64Alphabet + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet))
				.collect(ImmutableList.toImmutableList());

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ConfirmVoteAgreementInput(notBase64Encoded));

		final String expectedMessage = "The given string is not a valid Base64 encoded string. [string:";
		assertTrue(exception.getMessage().startsWith(expectedMessage));
	}
}
