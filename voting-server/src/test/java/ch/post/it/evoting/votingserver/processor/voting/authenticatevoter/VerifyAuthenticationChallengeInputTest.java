/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeInput;

class VerifyAuthenticationChallengeInputTest {

	private static final Random RANDOM = RandomFactory.createRandom();

	private String credentialId;
	private String derivedAuthenticationChallenge;
	private String baseAuthenticationChallenge;

	@BeforeEach
	void setup() {
		credentialId = RANDOM.genRandomBase16String(32);
		derivedAuthenticationChallenge = RANDOM.genRandomBase64String(44);
		baseAuthenticationChallenge = RANDOM.genRandomBase64String(44);
	}

	@Test
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new VerifyAuthenticationChallengeInput(null, derivedAuthenticationChallenge, baseAuthenticationChallenge));
		assertThrows(NullPointerException.class, () -> new VerifyAuthenticationChallengeInput(credentialId, null, baseAuthenticationChallenge));
		assertThrows(NullPointerException.class, () -> new VerifyAuthenticationChallengeInput(credentialId, derivedAuthenticationChallenge, null));
	}

	@Test
	void constructWithCredentialIdNotValidUuidThrows() {
		final String tooShortCredentialId = credentialId.substring(1);
		assertThrows(FailedValidationException.class,
				() -> new VerifyAuthenticationChallengeInput(tooShortCredentialId, derivedAuthenticationChallenge, baseAuthenticationChallenge));
		final String tooLongCredentialId = credentialId + "1";
		assertThrows(FailedValidationException.class,
				() -> new VerifyAuthenticationChallengeInput(tooLongCredentialId, derivedAuthenticationChallenge, baseAuthenticationChallenge));
		final String credentialIdBadCharacter = "?" + credentialId;
		assertThrows(FailedValidationException.class,
				() -> new VerifyAuthenticationChallengeInput(credentialIdBadCharacter, derivedAuthenticationChallenge, baseAuthenticationChallenge));
	}

	@Test
	void constructWithChallengesNotBase64Throws() {
		final String badDerivedAuthenticationChallenge = "invalid!";
		assertThrows(FailedValidationException.class,
				() -> new VerifyAuthenticationChallengeInput(credentialId, badDerivedAuthenticationChallenge, baseAuthenticationChallenge));
		final String badBaseAuthenticationChallenge = "invalid!";
		assertThrows(FailedValidationException.class,
				() -> new VerifyAuthenticationChallengeInput(credentialId, derivedAuthenticationChallenge, badBaseAuthenticationChallenge));
	}

	@Test
	void constructWithValidInputDoesNotThrow() {
		assertDoesNotThrow(() -> new VerifyAuthenticationChallengeInput(credentialId, derivedAuthenticationChallenge, baseAuthenticationChallenge));
	}
}
