/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("VerifyEncryptedExponentiationProofsContext with")
class VerifyEncryptedExponentiationProofsContextTest {

	private static GqGroup encryptionGroup;
	private static String electionEventId;
	private static String verificationCardId;
	private static int numberOfVotingOptions;

	@BeforeAll
	static void setUpAll() {
		encryptionGroup = GroupTestData.getGqGroup();

		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		electionEventId = uuidGenerator.generate();
		verificationCardId = uuidGenerator.generate();

		final Random random = RandomFactory.createRandom();
		numberOfVotingOptions = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS) + 1; // must be in range [1, n_sup]
	}

	@ParameterizedTest
	@MethodSource("provideNullParameters")
	@DisplayName("null parameter throws NullPointerException")
	void nullParametersThrows(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardId) {
		assertThrows(NullPointerException.class, () ->
				new VerifyEncryptedExponentiationProofsContext(encryptionGroup, electionEventId, verificationCardId, numberOfVotingOptions));
	}

	@ParameterizedTest
	@MethodSource("provideInvalidIds")
	@DisplayName("invalid ids throws FailedValidationException")
	void invalidIdsThrows(final String electionEventId, final String verificationCardId) {
		assertThrows(FailedValidationException.class, () ->
				new VerifyEncryptedExponentiationProofsContext(encryptionGroup, electionEventId, verificationCardId, numberOfVotingOptions));
	}

	@Test
	@DisplayName("too small number of voting options throws IllegalArgumentException")
	void tooSmallNumberOfVotingOptionsThrows() {
		final int tooSmallNumberOfVotingOptions = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
				new VerifyEncryptedExponentiationProofsContext(encryptionGroup, electionEventId, verificationCardId,
						tooSmallNumberOfVotingOptions));

		final String expected = String.format("The number of voting options must be strictly positive. [n: %s]", tooSmallNumberOfVotingOptions);
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("too big number of voting options throws IllegalArgumentException")
	void tooBigNumberOfVotingOptionsThrows() {
		final int tooBigNumberOfVotingOptions = MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
				new VerifyEncryptedExponentiationProofsContext(encryptionGroup, electionEventId, verificationCardId,
						tooBigNumberOfVotingOptions));

		final String expected = String.format(
				"The number of voting options must be smaller or equal to the maximum supported number of voting options. [n: %s, n_sup: %s]",
				tooBigNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParametersDoesNotThrow() {
		assertDoesNotThrow(() -> new VerifyEncryptedExponentiationProofsContext(encryptionGroup, electionEventId, verificationCardId,
				numberOfVotingOptions));
	}

	private static Stream<Arguments> provideNullParameters() {
		return Stream.of(
				Arguments.of(null, electionEventId, verificationCardId),
				Arguments.of(encryptionGroup, null, verificationCardId),
				Arguments.of(encryptionGroup, electionEventId, null)
		);
	}

	private static Stream<Arguments> provideInvalidIds() {
		return Stream.of(
				Arguments.of("invalid UUID", verificationCardId),
				Arguments.of(electionEventId, "invalid UUID")
		);
	}
}
