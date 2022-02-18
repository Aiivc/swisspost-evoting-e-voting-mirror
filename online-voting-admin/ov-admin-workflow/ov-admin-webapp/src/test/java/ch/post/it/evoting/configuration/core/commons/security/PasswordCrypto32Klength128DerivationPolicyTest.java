/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/*
 *
 */
package ch.post.it.evoting.configuration.core.commons.security;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.ConfigKDFDerivationParameters;
import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.ConfigPBKDFDerivationParameters;

/**
 * The Class PasswordCrypto32Klength128DerivationPolicyTest.
 */
public class PasswordCrypto32Klength128DerivationPolicyTest {

	/**
	 * The class under test.
	 */
	private final PasswordCrypto32Klength128DerivationPolicy classUnderTest = new PasswordCrypto32Klength128DerivationPolicy();

	/**
	 * Test get kdf derivation parameters.
	 */
	@Test
	public void testGetKDFDerivationParameters() {
		assertEquals(ConfigKDFDerivationParameters.MGF1_SHA256_BC, classUnderTest.getKDFDerivationParameters());
	}

	/**
	 * Test get pbkdf derivation parameters.
	 */
	@Test
	public void testGetPBKDFDerivationParameters() {
		assertEquals(ConfigPBKDFDerivationParameters.PBKDF2_32000_SHA256_256_SUNJCE_KL128, classUnderTest.getPBKDFDerivationParameters());
	}
}
