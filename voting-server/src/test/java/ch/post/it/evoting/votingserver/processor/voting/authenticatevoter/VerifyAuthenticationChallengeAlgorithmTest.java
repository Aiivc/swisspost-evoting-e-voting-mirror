/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static ch.post.it.evoting.cryptoprimitives.internal.utils.ByteArrays.cutToBitLength;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToByteArray;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.stringToByteArray;
import static com.google.common.primitives.Bytes.concat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.voting.AuthenticationStep;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeAlgorithm;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeContext;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeInput;
import ch.post.it.evoting.votingserver.processor.voting.VerifyAuthenticationChallengeOutput;

@DisplayName("VerifyAuthenticationChallenge with")
class VerifyAuthenticationChallengeAlgorithmTest {

	private static final int UUID_LENGTH = 32;
	private static final int BASE64_LENGTH = 44;
	private static final List<AuthenticationStep> VALID_AUTHENTICATION_STEPS = Arrays.asList(AuthenticationStep.values());
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final Random random = RandomFactory.createRandom();
	private static final Hash hash = HashFactory.createHash();
	private static final Argon2 argon2 = Argon2Factory.createArgon2(Argon2Profile.TEST.getContext());
	private static final Base64 base64 = BaseEncodingFactory.createBase64();

	private static VerificationCardService verificationCardService;
	private static VerifyAuthenticationChallengeAlgorithm algorithm;

	private VerifyAuthenticationChallengeContext context;
	private VerifyAuthenticationChallengeInput input;

	@BeforeAll
	static void setupAll() {
		verificationCardService = mock(VerificationCardService.class);
		algorithm = new VerifyAuthenticationChallengeAlgorithm(hash, argon2, base64, verificationCardService);
	}

	@BeforeEach
	void setup() {
		final String electionEventId = random.genRandomBase16String(UUID_LENGTH);
		final AuthenticationStep authenticationStep = VALID_AUTHENTICATION_STEPS.get(SECURE_RANDOM.nextInt(VALID_AUTHENTICATION_STEPS.size()));
		context = new VerifyAuthenticationChallengeContext(electionEventId, authenticationStep);

		final String credentialId = random.genRandomBase16String(UUID_LENGTH);
		final String derivedAuthenticationChallenge = random.genRandomBase64String(BASE64_LENGTH);
		final String baseAuthenticationChallenge = random.genRandomBase64String(BASE64_LENGTH);
		input = new VerifyAuthenticationChallengeInput(credentialId, derivedAuthenticationChallenge, baseAuthenticationChallenge);
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException")
	void verifyAuthenticationChallengeWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> algorithm.verifyAuthenticationChallenge(context, null));
		assertThrows(NullPointerException.class, () -> algorithm.verifyAuthenticationChallenge(null, input));
	}

	@Test
	@DisplayName("with verifiable authentication challenge returns true")
	void verifyAuthenticationChallengeWithCorrectInputReturnsTrue() {
		when(verificationCardService.getAuthenticationAttempts(input.credentialId())).thenReturn(4);
		when(verificationCardService.getLastTimeStep(input.credentialId())).thenReturn(getTimeStep() - 1);
		when(verificationCardService.getLastSuccessfulAuthenticationChallenge(input.credentialId())).thenReturn(
				random.genRandomBase64String(40));
		final VerifyAuthenticationChallengeInput verifyingInput = getAuthenticationChallenge(context.electionEventId(), input.credentialId(),
				context.authenticationStep(), input.baseAuthenticationChallenge());
		final VerifyAuthenticationChallengeOutput output = assertDoesNotThrow(() -> algorithm.verifyAuthenticationChallenge(context, verifyingInput));
		assertEquals(VerifyAuthenticationChallengeOutput.success(), output);
	}

	@Test
	@DisplayName("with authentication challenge not verifiable returns false")
	void verifyAuthenticationChallengeWithCorrectInputReturnsFalse() {
		when(verificationCardService.getAuthenticationAttempts(input.credentialId())).thenReturn(4);
		when(verificationCardService.getLastTimeStep(input.credentialId())).thenReturn(getTimeStep() - 1);
		when(verificationCardService.getLastSuccessfulAuthenticationChallenge(input.credentialId())).thenReturn(
				random.genRandomBase64String(40));
		final VerifyAuthenticationChallengeOutput output = assertDoesNotThrow(() -> algorithm.verifyAuthenticationChallenge(context, input));
		assertNotEquals(VerifyAuthenticationChallengeOutput.success(), output);

		verify(verificationCardService, Mockito.times(1)).incrementAuthenticationAttempts(input.credentialId());
	}

	@Test
	@DisplayName("number of attempts equals 5 or greater returns false")
	void verifyAuthenticationChallengeWithNumberOfAttemptsEqualsFiveReturnsFalse() {
		when(verificationCardService.getAuthenticationAttempts(input.credentialId())).thenReturn(5);
		when(verificationCardService.getLastTimeStep(input.credentialId())).thenReturn(getTimeStep() - 1);
		when(verificationCardService.getLastSuccessfulAuthenticationChallenge(input.credentialId())).thenReturn(
				random.genRandomBase64String(40));
		final String errorMessage = String.format(
				"The credentialId %s already used the maximum number of authentication attempts and is no longer allowed to authenticate.",
				input.credentialId());

		final VerifyAuthenticationChallengeOutput output = assertDoesNotThrow(() -> algorithm.verifyAuthenticationChallenge(context, input));
		assertEquals(VerifyAuthenticationChallengeOutput.authenticationChallengeError(errorMessage), output);

		verify(verificationCardService, Mockito.times(0)).incrementAuthenticationAttempts(input.credentialId());
	}

	@Test
	@DisplayName("last timestamp greater than current timestamp returns false")
	void verifyAuthenticationChallengeWithLastTimestampGreaterThanCurrentTimestampReturnsFalse() {
		when(verificationCardService.getAuthenticationAttempts(input.credentialId())).thenReturn(4);
		final long lastTimeStep = getTimeStep();
		when(verificationCardService.getLastTimeStep(input.credentialId())).thenReturn(lastTimeStep + 1);
		when(verificationCardService.getLastSuccessfulAuthenticationChallenge(input.credentialId())).thenReturn(
				random.genRandomBase64String(40));
		final String errorMessage = String.format(
				"For the credentialID %s the time step (%d) of the current authentication attempt equals or is less than the time step of the last successful authentication attempt. The voter must wait for the next time step before the next authentication attempt.",
				input.credentialId(), lastTimeStep);

		final VerifyAuthenticationChallengeOutput output = assertDoesNotThrow(() -> algorithm.verifyAuthenticationChallenge(context, input));
		assertEquals(VerifyAuthenticationChallengeOutput.authenticationChallengeError(errorMessage), output);

		verify(verificationCardService, Mockito.times(0)).incrementAuthenticationAttempts(input.credentialId());
	}

	@Test
	@DisplayName("current authentication challenge equals last authentication attempt")
	void verifyAuthenticationChallengeWithLastChallengeEqualsCurrentChallengeReturnsFalse() {
		when(verificationCardService.getAuthenticationAttempts(input.credentialId())).thenReturn(4);
		when(verificationCardService.getLastTimeStep(input.credentialId())).thenReturn(getTimeStep() - 1);
		when(verificationCardService.getLastSuccessfulAuthenticationChallenge(input.credentialId())).thenReturn(
				input.derivedAuthenticationChallenge());
		final String errorMessage = String.format(
				"The current authentication challenge (%s) equals the last authentication attempt. The voter must wait for the next time step before the next authentication attempt.",
				input.derivedAuthenticationChallenge());

		final VerifyAuthenticationChallengeOutput output = assertDoesNotThrow(() -> algorithm.verifyAuthenticationChallenge(context, input));
		assertEquals(VerifyAuthenticationChallengeOutput.authenticationChallengeError(errorMessage), output);

		verify(verificationCardService, Mockito.times(0)).incrementAuthenticationAttempts(input.credentialId());
	}

	private long getTimeStep() {
		return Instant.now().getEpochSecond() / 30;
	}

	private VerifyAuthenticationChallengeInput getAuthenticationChallenge(final String electionEventId, final String credentialId,
			final AuthenticationStep authenticationStep, final String baseAuthenticationChallenge) {
		final byte[] salt = cutToBitLength(
				hash.recursiveHash(HashableString.from(electionEventId), HashableString.from(credentialId), HashableString.from("dAuth"),
						HashableString.from(authenticationStep.getName())), 128);
		final BigInteger timestamp = BigInteger.valueOf(getTimeStep());
		final byte[] authenticationBytes = argon2.getArgon2id(concat(stringToByteArray(baseAuthenticationChallenge), integerToByteArray(timestamp)),
				salt);
		final String derivedAuthenticationChallenge = base64.base64Encode(authenticationBytes);

		return new VerifyAuthenticationChallengeInput(credentialId, derivedAuthenticationChallenge, baseAuthenticationChallenge);
	}
}
