/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.commons.Constants;

class VerifyVotingClientProofsContextTest {

	private final int MIN_SElECTABLE_VOTING_OPTIONS = 1;

	private final Random rand = RandomFactory.createRandom();
	private final SecureRandom srand = new SecureRandom();

	private final String electionEventId = rand.genRandomBase16String(Constants.BASE16_ID_LENGTH).toLowerCase();
	private final String ballotBoxId = rand.genRandomBase16String(Constants.BASE16_ID_LENGTH).toLowerCase();

	@Test
	@DisplayName("Valid parameters do not throw")
	void validParametersTest() {
		final int selectableVotingOptions = srand.nextInt(MIN_SElECTABLE_VOTING_OPTIONS, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		final int allowedWriteIns = srand.nextInt(1, Integer.MAX_VALUE);

		final VerifyVotingClientProofsContext context = assertDoesNotThrow(() -> new VerifyVotingClientProofsContext.Builder()
				.setElectionEventId(electionEventId)
				.setNumberOfSelectableVotingOptions(selectableVotingOptions)
				.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns)
				.build());

		assertEquals(context.getElectionEventId(), electionEventId, "Context electionEventId no equal");
		assertEquals(context.getNumberOfSelectableVotingOptions(), selectableVotingOptions, "Context numberOfSelectableVotingOptions no equal");
		assertEquals(context.getNumberOfAllowedWriteInsPlusOne(), allowedWriteIns, "Context numberOfAllowedWriteInsPlusOne no equal");
	}

	@Nested
	@DisplayName("Throws NullPointerException when")
	class NullArgumentTest {
		private final int selectableVotingOptions = srand.nextInt(MIN_SElECTABLE_VOTING_OPTIONS, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		private final int allowedWriteIns = srand.nextInt(1, Integer.MAX_VALUE);

		@Test
		@DisplayName("all arguments are null")
		void constructWithNullArguments() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder();

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("electionEventId is null")
		void constructWithElectionEventId() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setNumberOfSelectableVotingOptions(selectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}
	}

	@Nested
	@DisplayName("Throws IllegalArgumentException when")
	class InvalidArgumentTest {
		private final int numberOfSelectableVotingOptions = srand.nextInt(MIN_SElECTABLE_VOTING_OPTIONS,
				MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		private final int numberOfAllowedWriteInsPlusOne = srand.nextInt(1, Integer.MAX_VALUE);

		@Test
		@DisplayName("electionEventId is invalid UUID")
		void invalidElectionEventIdTest() {
			final String invalidElectionEventId = electionEventId.toUpperCase();

			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setElectionEventId(invalidElectionEventId)
					.setNumberOfSelectableVotingOptions(numberOfSelectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(numberOfAllowedWriteInsPlusOne);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage =
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdef]{32}$].",
							invalidElectionEventId);

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("numberOfSelectableVotingOptions is not between [0, 120]")
		void invalidNumberOfSelectableVotingOptionsTest() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setElectionEventId(electionEventId)
					.setNumberOfAllowedWriteInsPlusOne(numberOfAllowedWriteInsPlusOne);

			assertAll(
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfSelectableVotingOptions(
								MIN_SElECTABLE_VOTING_OPTIONS - 1);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(String.format("The number of selectable voting options should be greater or equal to one. [psi: %s]",
								MIN_SElECTABLE_VOTING_OPTIONS - 1), ex.getMessage());
					},
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfSelectableVotingOptions(
								MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(String.format("The number of selectable voting options should be smaller or equal to %s. [psi: %s]",
								MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1), ex.getMessage());
					}
			);
		}

		@Test
		@DisplayName("numberOfAllowedWriteInsPlusOne < 1")
		void invalidNumberOfAllowedWriteInsPlusOneTest() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setElectionEventId(electionEventId)
					.setNumberOfSelectableVotingOptions(numberOfSelectableVotingOptions);

			assertAll(
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfAllowedWriteInsPlusOne(-1);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(
								String.format("The number of allowed write ins plus one must be a strictly positive number. [delta_hat: %s]", -1),
								ex.getMessage());
					},
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfAllowedWriteInsPlusOne(0);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(String.format("The number of allowed write ins plus one must be a strictly positive number. [delta_hat: %s]", 0),
								ex.getMessage());
					},
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfAllowedWriteInsPlusOne(1);
						assertDoesNotThrow(invalidBuilder::build);
					}
			);
		}
	}
}
