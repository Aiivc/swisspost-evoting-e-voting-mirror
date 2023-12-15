/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Calling getElectionEventEncryptionParameters with")
class GetElectionEventEncryptionParametersAlgorithmTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private static GetElectionEventEncryptionParametersAlgorithm encryptionParametersAlgorithm;

	private String seed;
	private int omega;

	@BeforeAll
	static void setupAll() {
		encryptionParametersAlgorithm = new GetElectionEventEncryptionParametersAlgorithm(ElGamalFactory.createElGamal());
	}

	@BeforeEach
	void setup() {
		seed = RANDOM.genRandomString(10, base16Alphabet);
		omega = SECURE_RANDOM.nextInt(1, 3000);
	}

	@Test
	@DisplayName("null seed or zero omega throws an Exception")
	void getElectionEventEncryptionParametersWithInvalidArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> encryptionParametersAlgorithm.getElectionEventEncryptionParameters(omega, null));
		assertThrows(IllegalArgumentException.class, () -> encryptionParametersAlgorithm.getElectionEventEncryptionParameters(0, seed));
	}

	@Test
	@DisplayName("invalid seed throws FailedValidationException")
	void getElectionEventEncryptionParametersWithInvalidSeedThrows() {
		assertThrows(FailedValidationException.class, () -> encryptionParametersAlgorithm.getElectionEventEncryptionParameters(omega, "123"));
	}

	@Test
	@DisplayName("valid arguments generates output")
	void getElectionEventEncryptionParametersWithValidArgumentsSucceeds() {
		assertDoesNotThrow(() -> encryptionParametersAlgorithm.getElectionEventEncryptionParameters(omega, "NE_20231117_PP01"));
	}

}
