/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.domain.ElectionSetupUtils;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class GenCredDatInputTest {

	private final static int bound = 12;
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private final Random rand = RandomFactory.createRandom();
	private final SecureRandom srand = new SecureRandom();
	private final ZqGroup zqGroup = GroupTestData.getZqGroup();
	private final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
	private final int size = srand.nextInt(bound) + 1;

	private final List<String> verificationCardIds = List.copyOf(
			Stream.generate(() -> rand.genRandomString(ID_LENGTH, base16Alphabet)).limit(size).toList());
	private final GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys =
			Stream.generate(zqGroupGenerator::genRandomZqElementMember).limit(size).collect(GroupVector.toGroupVector());
	private final List<String> startVotingKeys = List.copyOf(
			Stream.generate(ElectionSetupUtils::genStartVotingKey).limit(size).toList());

	@Test
	@DisplayName("happyPath")
	void happyPath() {

		final GenCredDatInput input = assertDoesNotThrow(() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeys));

		assertTrue(input.verificationCardIds().containsAll(verificationCardIds), "Input verificationCardIds does not contains all elements");
		assertTrue(input.verificationCardSecretKeys().stream()
						.allMatch(vl -> verificationCardSecretKeys.stream().allMatch(vr -> vr.getGroup().getQ().equals(vl.getGroup().getQ()))),
				"Input verificationCardSecretKeys has different GqGroup");
		assertTrue(input.verificationCardSecretKeys().stream()
						.allMatch(elt1 -> verificationCardSecretKeys.stream().anyMatch(elt2 -> elt2.equals(elt1))),
				"Input verificationCardSecretKeys does not contains all elements");
		assertTrue(input.startVotingKeys().containsAll(startVotingKeys), "Input startVotingKeys does not contains all elements");
	}

	@Nested
	@DisplayName("A null arguments throws a NullPointerException")
	class NullArgumentThrowsNullPointerException {

		@Test
		@DisplayName("all arguments null")
		void constructWithNullArguments() {
			final NullPointerException ex =
					assertThrows(NullPointerException.class, () -> new GenCredDatInput(null, null, null));

			final String expectedMessage = null;

			assertEquals(expectedMessage, ex.getMessage());
		}

		@Test
		@DisplayName("verificationCardIds argument null")
		void verificationCardIdsTest() {
			final NullPointerException ex =
					assertThrows(NullPointerException.class, () -> new GenCredDatInput(null, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = null;

			assertEquals(expectedMessage, ex.getMessage());
		}

		@Test
		@DisplayName("verificationCardSecretKeys argument null")
		void verificationCardSecretKeysTest() {
			final NullPointerException ex =
					assertThrows(NullPointerException.class, () -> new GenCredDatInput(verificationCardIds, null, startVotingKeys));

			final String expectedMessage = null;

			assertEquals(expectedMessage, ex.getMessage());
		}

		@Test
		@DisplayName("startVotingKeys argument null")
		void startVotingKeysTest() {
			final NullPointerException ex =
					assertThrows(NullPointerException.class, () -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, null));

			final String expectedMessage = null;

			assertEquals(expectedMessage, ex.getMessage());
		}

		@Test
		@DisplayName("all argument not null")
		void allArgumentsTest() {
			assertDoesNotThrow(() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeys));
		}
	}

	@Nested
	@DisplayName("Invalid arguments throws an Exception")
	class InvalidArgumentThrowsException {

		@Test
		@DisplayName("verificationCardIds argument empty")
		void invalidVerificationCardIdsTest() {
			final List<String> verificationCardIds = List.of();

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = "The vector of verification card ID must not be empty.";

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("verificationCardIds has element with item =/ length")
		void elementsDifferenLengthVerificationCardIdsTest() {
			final List<String> verificationCardIdsElementDifferentLength = List.copyOf(
					Stream.generate(() -> rand.genRandomString(ID_LENGTH - 1, base16Alphabet)).limit(size).toList());

			final FailedValidationException ex = assertThrows(FailedValidationException.class,
					() -> new GenCredDatInput(verificationCardIdsElementDifferentLength, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = "The given string does not comply with the required format.";

			assertTrue(ex.getMessage().startsWith(expectedMessage));
		}

		@Test
		@DisplayName("verificationCardIds has element without the padding character =")
		void elementsWithPaddingStartVerificationCardIdsTest() {
			List<String> verificationCardIdsElementWithPadding = List.copyOf(
					Stream.generate(() -> rand.genRandomString(ID_LENGTH - 1, base16Alphabet) + "=").limit(size)
							.toList());

			final FailedValidationException ex = assertThrows(FailedValidationException.class,
					() -> new GenCredDatInput(verificationCardIdsElementWithPadding, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = "The given string does not comply with the required format.";

			assertTrue(ex.getMessage().startsWith(expectedMessage));
		}

		@Test
		@DisplayName("verificationCardSecretKeys argument empty")
		void emptyVerificationCardSecretKeysTest() {
			final GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys = GroupVector.of();

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = "The vector of verification card secret key must not be empty.";

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("verificationCardSecretKeys argument invalid size")
		void invalidVerificationCardSecretKeysTest() {
			final GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys =
					Stream.generate(zqGroupGenerator::genRandomZqElementMember).limit(size + 1).collect(GroupVector.toGroupVector());

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = "All vectors must have the same size.";

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("startVotingKeys argument empty")
		void invalidStartVotingKeysTest() {
			final List<String> startVotingKeys = List.of();

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeys));

			final String expectedMessage = "The start voting keys must not be empty.";

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("startVotingKeys has element with item =/ length")
		void elementsDifferentLengthStartVotingKeysTest() {
			final List<String> startVotingKeysElementDifferentLength = List.copyOf(
					Stream.generate(() -> rand.genRandomString(ID_LENGTH - 1, base16Alphabet)).limit(size).toList());

			final FailedValidationException ex = assertThrows(FailedValidationException.class,
					() -> new GenCredDatInput(verificationCardIds, verificationCardSecretKeys, startVotingKeysElementDifferentLength));

			final String expectedMessage = "The given string has not the expected Start Voting Key length.";

			assertTrue(ex.getMessage().startsWith(expectedMessage));
		}
	}
}
