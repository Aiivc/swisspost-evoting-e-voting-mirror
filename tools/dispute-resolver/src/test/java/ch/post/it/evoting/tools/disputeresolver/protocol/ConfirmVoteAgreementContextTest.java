/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("ConfirmVoteAgreementContext with")
class ConfirmVoteAgreementContextTest {

	private static Random random;
	private static Alphabet base64Alphabet;
	private static String electionEventId;
	private static String verificationCardSetId;
	private static String verificationCardId;
	private static ImmutableList<String> longVoteCastReturnCodesAllowList;

	private ConfirmVoteAgreementContext.Builder contextBuilder;

	@BeforeEach
	void setup() {
		random = RandomFactory.createRandom();
		base64Alphabet = Base64Alphabet.getInstance();
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final int numberOfEligibleVoters = random.genRandomInteger(15) + 1;
		longVoteCastReturnCodesAllowList = IntStream.range(0, numberOfEligibleVoters)
				.mapToObj(i -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());

		contextBuilder = new ConfirmVoteAgreementContext.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList);
	}

	@Test
	@DisplayName("valid arguments does not throw.")
	void validArgumentsDoesNotThrow() {
		assertDoesNotThrow(() -> contextBuilder.build());
	}

	private static Stream<Arguments> nullArgumentsProvider() {
		return Stream.of(
				Arguments.of(null, verificationCardSetId, verificationCardId, longVoteCastReturnCodesAllowList),
				Arguments.of(electionEventId, null, verificationCardId, longVoteCastReturnCodesAllowList),
				Arguments.of(electionEventId, verificationCardSetId, null, longVoteCastReturnCodesAllowList),
				Arguments.of(electionEventId, verificationCardSetId, verificationCardId, null)
		);
	}

	@ParameterizedTest
	@MethodSource("nullArgumentsProvider")
	@DisplayName("null arguments throws a NullPointerException.")
	void nullArgumentsThrowsNullPointerException(final String electionEventId, final String verificationCardSetId, final String verificationCardId,
			final ImmutableList<String> longVoteCastReturnCodesAllowList) {

		final ConfirmVoteAgreementContext.Builder contextBuilderWithNull = new ConfirmVoteAgreementContext.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList);

		assertThrows(NullPointerException.class, contextBuilderWithNull::build);
	}

	private static Stream<Arguments> invalidIdProvider() {
		return Stream.of(
				Arguments.of("invalidElectionEventId", verificationCardSetId, verificationCardId, "invalidElectionEventId"),
				Arguments.of(electionEventId, "invalidVerificationCardSetId", verificationCardId, "invalidVerificationCardSetId"),
				Arguments.of(electionEventId, verificationCardSetId, "invalidVerificationCardId", "invalidVerificationCardId")
		);
	}

	@ParameterizedTest
	@MethodSource("invalidIdProvider")
	@DisplayName("an invalid id throws a FailedValidationException.")
	void invalidIdThrowsFailedValidationException(final String electionEventId, final String verificationCardSetId, final String verificationCardId,
			final String invalidId) {
		final ConfirmVoteAgreementContext.Builder contextBuilderWithInvalidId = contextBuilder.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId);

		final FailedValidationException exception = assertThrows(FailedValidationException.class, contextBuilderWithInvalidId::build);

		final String expectedMessage =
				String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
						invalidId);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("empty longVoteCastReturnCodesAllowList throws an IllegalArgumentException.")
	void emptyLongVoteCastReturnCodesAllowListThrowsIllegalArgumentException() {
		final ConfirmVoteAgreementContext.Builder builder = contextBuilder.setLongVoteCastReturnCodesAllowList(ImmutableList.emptyList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "The long Vote Cast Return Codes allow list must have at least one element.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("wrong size longVoteCastReturnCodesAllowList element throws an IllegalArgumentException.")
	void wrongSizeLongVoteCastReturnCodesAllowListElementThrowsIllegalArgumentException() {
		final ImmutableList<String> wrongSizeElement = IntStream.range(0, 5)
				.mapToObj(i -> random.genRandomString(i == 1 ? BASE64_ENCODED_HASH_OUTPUT_LENGTH + 1 : BASE64_ENCODED_HASH_OUTPUT_LENGTH,
						base64Alphabet))
				.collect(ImmutableList.toImmutableList());
		final ConfirmVoteAgreementContext.Builder builder = contextBuilder.setLongVoteCastReturnCodesAllowList(
				wrongSizeElement);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The length of the long Vote Cast Return Codes allow list elements must be equal to l_HB64. [l_HB64: %s]",
				BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("not Base64 encoded longVoteCastReturnCodesAllowList throws an FailedValidationException.")
	void notBase64EncodedLongVoteCastReturnCodesAllowListThrowsFailedValidationException() {
		final String notInBase64Alphabet = "!";
		final ImmutableList<String> notBase64Encoded = IntStream.range(0, 5)
				.mapToObj(i -> notInBase64Alphabet + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet))
				.collect(ImmutableList.toImmutableList());
		final ConfirmVoteAgreementContext.Builder builder = contextBuilder.setLongVoteCastReturnCodesAllowList(notBase64Encoded);

		final FailedValidationException exception = assertThrows(FailedValidationException.class, builder::build);

		final String expectedMessage = "The given string is not a valid Base64 encoded string. [string:";
		assertTrue(exception.getMessage().startsWith(expectedMessage));
	}
}
