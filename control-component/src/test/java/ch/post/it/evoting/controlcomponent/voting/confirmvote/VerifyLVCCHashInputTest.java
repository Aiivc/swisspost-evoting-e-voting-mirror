/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.voting.confirmvote;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.controlcomponent.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

@DisplayName("Building a VerifyLVCCHashInput with")
class VerifyLVCCHashInputTest {

	private static final Random random = RandomFactory.createRandom();
	private static final int ID_SIZE = 32;

	private List<String> otherCCRhlVCC;
	private VerifyLVCCHashInput.Builder inputBuilder;

	@BeforeEach
	void setup() {
		String hlVCC1 = random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		otherCCRhlVCC = Stream.generate(() -> random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH)).limit(3).collect(Collectors.toList());
		String verificationCardId = random.genRandomBase16String(ID_SIZE);
		inputBuilder = new VerifyLVCCHashInput.Builder()
				.setVerificationCardId(verificationCardId)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCode -> true)
				.setCcrjHashedLongVoteCastReturnCode(hlVCC1)
				.setOtherCCRsHashedLongVoteCastReturnCodes(otherCCRhlVCC);
	}

	private static Stream<Arguments> nullArgumentProvider() {
		String hlVCC1 = random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		final List<String> otherCCRhlVCC = Stream.generate(() -> random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH)).limit(3).toList();
		String verificationCardId = random.genRandomBase16String(ID_SIZE).toLowerCase();
		final LongVoteCastReturnCodesAllowList longVoteCastReturnCodesAllowList = longVoteCastReturnCode -> true;
		return Stream.of(
				Arguments.of(new VerifyLVCCHashInput.Builder()
						.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
						.setCcrjHashedLongVoteCastReturnCode(hlVCC1)
						.setOtherCCRsHashedLongVoteCastReturnCodes(otherCCRhlVCC)),
				Arguments.of(new VerifyLVCCHashInput.Builder()
						.setVerificationCardId(verificationCardId)
						.setCcrjHashedLongVoteCastReturnCode(hlVCC1)
						.setOtherCCRsHashedLongVoteCastReturnCodes(otherCCRhlVCC)),
				Arguments.of(new VerifyLVCCHashInput.Builder()
						.setVerificationCardId(verificationCardId)
						.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
						.setOtherCCRsHashedLongVoteCastReturnCodes(otherCCRhlVCC)),
				Arguments.of(new VerifyLVCCHashInput.Builder()
						.setVerificationCardId(verificationCardId)
						.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
						.setCcrjHashedLongVoteCastReturnCode(hlVCC1))
		);
	}

	@ParameterizedTest
	@MethodSource("nullArgumentProvider")
	@DisplayName("null arguments throws a NullPointerException")
	void buildVerifyLVCCHashInputWithNullArgumentsThrows(final VerifyLVCCHashInput.Builder builder) {
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("too few other CCRs hashed Long Vote Cast Return Codes throws an IllegalArgumentException")
	void buildVerifyLVCCHashInputWithTooFewOtherCCRsHashedLongVoteCastReturnCodesThrows() {
		otherCCRhlVCC = Stream.generate(() -> random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH)).limit(2).collect(Collectors.toList());
		final VerifyLVCCHashInput.Builder otherInput = inputBuilder.setOtherCCRsHashedLongVoteCastReturnCodes(otherCCRhlVCC);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, otherInput::build);
		assertEquals("The number of other CCRs hashed long Vote Cast Return Codes must be equal to the number of known node ids - 1.",
				exception.getMessage());
	}

	@Test
	@DisplayName("too many other CCRs hashed Long Vote Cast Return Codes throws an IllegalArgumentException")
	void buildVerifyLVCCHashInputWithTooManyOtherCCRsHashedLongVoteCastReturnCodesThrows() {
		otherCCRhlVCC = Stream.generate(() -> random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH)).limit(4).collect(Collectors.toList());
		final VerifyLVCCHashInput.Builder otherInput = inputBuilder.setOtherCCRsHashedLongVoteCastReturnCodes(otherCCRhlVCC);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, otherInput::build);
		assertEquals("The number of other CCRs hashed long Vote Cast Return Codes must be equal to the number of known node ids - 1.",
				exception.getMessage());
	}
}
