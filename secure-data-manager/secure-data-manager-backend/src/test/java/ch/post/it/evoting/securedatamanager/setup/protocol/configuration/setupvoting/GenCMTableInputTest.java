/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("GenCMTableInput constructed with")
class GenCMTableInputTest extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final SecureRandom secureRandom = new SecureRandom();

	private static List<String> verificationCardIds;
	private static GroupVector<GqElement, GqGroup> preVoteCastReturnCodes;
	private static GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes;

	@BeforeEach
	void setUp() {
		initializeParameters();
	}

	@Test
	@DisplayName("any null parameter throws NullPointerException")
	void anyNullParamThrows() {
		assertThrows(NullPointerException.class, () -> new GenCMTableInput(null, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes));
		assertThrows(NullPointerException.class, () -> new GenCMTableInput(verificationCardIds, null, preVoteCastReturnCodes));
		assertThrows(NullPointerException.class, () -> new GenCMTableInput(verificationCardIds, encryptedPreChoiceReturnCodes, null));
	}

	@Test
	@DisplayName("invalid UUID values throws FailedValidationException")
	void invalidUUIDThrows() {
		final List<String> invalidUUID = List.of("invalidUUID");

		assertThrows(FailedValidationException.class, () -> new GenCMTableInput(invalidUUID, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes));
	}

	@ParameterizedTest
	@MethodSource("provideEmptyElementSize")
	@DisplayName("empty elements size throws IllegalArgumentException")
	void emptyElementSizeThrows(final List<String> verificationCardIds,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes,
			final GroupVector<GqElement, GqGroup> preVoteCastReturnCodes) {

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GenCMTableInput(verificationCardIds, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes));
		assertEquals("All inputs must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@ParameterizedTest
	@MethodSource("provideIncorrectElementSize")
	@DisplayName("incorrect elements size throws IllegalArgumentException")
	void incorrectElementSizeThrows(final List<String> verificationCardIds,
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes,
			final GroupVector<GqElement, GqGroup> preVoteCastReturnCodes) {

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GenCMTableInput(verificationCardIds, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes));
		assertEquals("All inputs sizes must be the same.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("incorrect group throws IllegalArgumentException")
	void incorrectGroupThrows() {
		final GroupVector<GqElement, GqGroup> otherPreVoteCastReturnCodes = otherGqGroupGenerator.genRandomGqElementVector(
				preVoteCastReturnCodes.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GenCMTableInput(verificationCardIds, encryptedPreChoiceReturnCodes, otherPreVoteCastReturnCodes));
		assertEquals("All inputs must have the same Gq group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParamsDoesNotThrow() {
		final GenCMTableInput genCMTableInput = assertDoesNotThrow(
				() -> new GenCMTableInput(verificationCardIds, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes));

		assertEquals(verificationCardIds, genCMTableInput.verificationCardIds());
		assertEquals(encryptedPreChoiceReturnCodes, genCMTableInput.encryptedPreChoiceReturnCodes());
		assertEquals(preVoteCastReturnCodes, genCMTableInput.preVoteCastReturnCodes());
		assertEquals(encryptedPreChoiceReturnCodes.getGroup(), genCMTableInput.getGroup());
	}

	private static void initializeParameters() {
		final int N_e = secureRandom.nextInt(1, 10);
		verificationCardIds = IntStream.range(0, N_e)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();

		final int n = secureRandom.nextInt(1, 5);
		encryptedPreChoiceReturnCodes = elGamalGenerator.genRandomCiphertextVector(N_e, n);

		preVoteCastReturnCodes = gqGroupGenerator.genRandomGqElementVector(N_e);
	}

	private static Stream<Arguments> provideEmptyElementSize() {
		initializeParameters();

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> emptyVector = elGamalGenerator.genRandomCiphertextVector(0, 0);

		return Stream.of(
				Arguments.of(List.of(), encryptedPreChoiceReturnCodes, preVoteCastReturnCodes),
				Arguments.of(verificationCardIds, emptyVector, preVoteCastReturnCodes),
				Arguments.of(verificationCardIds, encryptedPreChoiceReturnCodes, emptyVector)
		);
	}

	private static Stream<Arguments> provideIncorrectElementSize() {
		initializeParameters();

		final List<String> invalidVerificationCardIds = IntStream.range(0, verificationCardIds.size() + 1)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> invalidEncryptedPreChoiceReturnCodes = elGamalGenerator.genRandomCiphertextVector(
				encryptedPreChoiceReturnCodes.size() + 1, encryptedPreChoiceReturnCodes.getElementSize());
		final GroupVector<GqElement, GqGroup> invalidPreVoteCastReturnCodes = gqGroupGenerator.genRandomGqElementVector(
				preVoteCastReturnCodes.size() + 1);

		return Stream.of(
				Arguments.of(invalidVerificationCardIds, encryptedPreChoiceReturnCodes, preVoteCastReturnCodes),
				Arguments.of(verificationCardIds, invalidEncryptedPreChoiceReturnCodes, preVoteCastReturnCodes),
				Arguments.of(verificationCardIds, encryptedPreChoiceReturnCodes, invalidPreVoteCastReturnCodes)
		);
	}

}