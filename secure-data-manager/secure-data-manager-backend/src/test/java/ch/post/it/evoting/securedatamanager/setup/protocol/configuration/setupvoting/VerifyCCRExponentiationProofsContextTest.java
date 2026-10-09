/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("VerifyCCRExponentiationProofsContext")
class VerifyCCRExponentiationProofsContextTest {

	@Nested
	@DisplayName("builder with")
	class Builder {

		private final Random random = RandomFactory.createRandom();
		private final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		private GqGroup encryptionGroup;
		private String electionEventId;
		private String verificationCardSetId;
		private ImmutableList<String> verificationCardIds;
		private int numberOfVotingOptions;
		private int maximumNumberOfVotingOptions;

		@BeforeEach
		void setUp() {
			encryptionGroup = GroupTestData.getGqGroup();

			final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();

			final int numberOfEligibleVoters = random.genRandomInteger(10) + 1;
			verificationCardIds = Stream.generate(uuidGenerator::generate)
					.limit(numberOfEligibleVoters)
					.collect(toImmutableList());

			maximumNumberOfVotingOptions = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS) + 1;
			numberOfVotingOptions = random.genRandomInteger(maximumNumberOfVotingOptions) + 1;
		}

		@Test
		@DisplayName("null encryption group throws NullPointerException")
		void nullEncryptionGroupThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(null)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			assertThrows(NullPointerException.class, builder::build);
		}

		@Test
		@DisplayName("null election event id throws NullPointerException")
		void nullElectionEventIdThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(null)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			assertThrows(NullPointerException.class, builder::build);
		}

		@Test
		@DisplayName("null verification card set id throws NullPointerException")
		void nullVerificationCardSetIdThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(null)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			assertThrows(NullPointerException.class, builder::build);
		}

		@Test
		@DisplayName("null verification card ids throws NullPointerException")
		void nullVerificationCardIdsThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(null)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			assertThrows(NullPointerException.class, builder::build);
		}

		@Test
		@DisplayName("invalid election event id throws FailedValidationException")
		void invalidElectionEventIdThrows() {
			final String invalidElectionEventId = "zdiauzdi134";

			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(invalidElectionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final FailedValidationException exception = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage = String.format(
					"The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
					invalidElectionEventId);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("invalid verification card set id throws FailedValidationException")
		void invalidVerificationCardSetIdThrows() {
			final String invalidVerificationCardSetId = "zdiauzdi134";

			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(invalidVerificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final FailedValidationException exception = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage = String.format(
					"The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
					invalidVerificationCardSetId);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("invalid verification card id throws FailedValidationException")
		void invalidVerificationCardIdThrows() {
			final String verificationCardId_invalid = "F51188102C2421385zS";
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(ImmutableList.of(verificationCardId_invalid))
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final FailedValidationException exception = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage = String.format(
					"The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
					verificationCardId_invalid);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("verification card id with padding character throws FailedValidationException")
		void paddedVerificationCardIdThrows() {
			final ImmutableList<String> verificationCardIdsElementWithPadding = Stream.generate(
							() -> random.genRandomString(ID_LENGTH - 1, base16Alphabet) + "=")
					.limit(verificationCardIds.size())
					.collect(toImmutableList());

			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIdsElementWithPadding)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);
			assertTrue(ex.getMessage().startsWith("The given string does not comply with the required format."));
		}

		@Test
		@DisplayName("duplicate verification card ids throws IllegalArgumentException")
		void duplicateVerificationCardIdsThrows() {
			final ImmutableList<String> duplicateVerificationCardIds = ImmutableList.of(verificationCardIds.get(0), verificationCardIds.get(0));
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(duplicateVerificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The verification card id list must not have duplicates.", exception.getMessage());
		}

		@Test
		@DisplayName("empty verification card ids throws IllegalArgumentException")
		void emptyVerificationCardIdsThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(ImmutableList.of())
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, builder::build);
			assertTrue(ex.getMessage().startsWith("The vector of verification card ids must have at least one element."));
		}

		@Test
		@DisplayName("zero number of voting options throws IllegalArgumentException")
		void zeroNumberOfVotingOptionsThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(0)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The number of voting options must be strictly positive.", exception.getMessage());
		}

		@Test
		@DisplayName("negative number of voting options throws IllegalArgumentException")
		void negativeNumberOfVotingOptionsThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(-50)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The number of voting options must be strictly positive.", exception.getMessage());
		}

		@Test
		@DisplayName("number of voting options greater than maximum throws IllegalArgumentException")
		void numberOfVotingOptionsGreaterThanMaximumThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(maximumNumberOfVotingOptions + 1)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

			final String expectedMessage = String.format(
					"The number of voting options must be smaller or equal to the maximum number of voting options. [n: %s, n_max: %s]",
					maximumNumberOfVotingOptions + 1, maximumNumberOfVotingOptions);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("zero maximum number of voting options throws IllegalArgumentException")
		void zeroMaximumNumberOfVotingOptionsThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(0);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The maximum number of voting options must be strictly positive.", exception.getMessage());
		}

		@Test
		@DisplayName("negative maximum number of voting options throws IllegalArgumentException")
		void negativeMaximumNumberOfVotingOptionsThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(-50);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
			assertEquals("The maximum number of voting options must be strictly positive.", exception.getMessage());
		}

		@Test
		@DisplayName("maximum number of voting options greater than supported throws IllegalArgumentException")
		void maximumNumberOfVotingOptionsGreaterThanSupportedThrows() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

			final String expectedMessage = String.format(
					"The maximum number of voting options must be smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
					MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("valid arguments does not throw")
		void validArguments() {
			final VerifyCCRExponentiationProofsContext.Builder builder = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions)
					.setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions);

			assertDoesNotThrow(builder::build);
		}
	}
}
