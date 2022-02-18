/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.ConfigKDFDerivationParameters;
import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.ConfigPBKDFDerivationParameters;
import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.DerivationPolicy;
import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.KDFDerivationPolicy;
import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.PBKDFDerivationPolicy;
import ch.post.it.evoting.cryptolib.primitives.derivation.constants.DerivationConstants;
import ch.post.it.evoting.cryptolib.primitives.securerandom.configuration.ConfigSecureRandomAlgorithmAndProvider;
import ch.post.it.evoting.cryptolib.primitives.securerandom.configuration.SecureRandomPolicy;

/**
 * The Class PasswordCryptoDerivationPolicy.
 */
public class PasswordCrypto32Klength128DerivationPolicy implements DerivationPolicy {

	/**
	 * Gets the KDF derivation parameters.
	 *
	 * @return the KDF derivation parameters
	 * @see KDFDerivationPolicy#getKDFDerivationParameters()
	 */
	@Override
	public ConfigKDFDerivationParameters getKDFDerivationParameters() {
		return ConfigKDFDerivationParameters.MGF1_SHA256_BC;
	}

	/**
	 * Gets the PBKDF derivation parameters.
	 *
	 * @return the PBKDF derivation parameters
	 * @see PBKDFDerivationPolicy#getPBKDFDerivationParameters()
	 */
	@Override
	public ConfigPBKDFDerivationParameters getPBKDFDerivationParameters() {
		return ConfigPBKDFDerivationParameters.PBKDF2_32000_SHA256_256_SUNJCE_KL128;
	}

	/**
	 * Gets the secure random algorithm and provider.
	 *
	 * @return the secure random algorithm and provider
	 * @see SecureRandomPolicy#getSecureRandomAlgorithmAndProvider()
	 */
	@Override
	public ConfigSecureRandomAlgorithmAndProvider getSecureRandomAlgorithmAndProvider() {
		String operatingSystem = System.getProperty("os.name").toLowerCase();

		if (operatingSystem.indexOf("win") >= 0) {
			return ConfigSecureRandomAlgorithmAndProvider.PRNG_SUN_MSCAPI;
		} else {
			return ConfigSecureRandomAlgorithmAndProvider.NATIVE_PRNG_SUN;
		}
	}

	@Override
	public int getPBKDFDerivationMinPasswordLength() {
		return DerivationConstants.MINIMUM_PBKDF_PASSWORD_LENGTH;
	}

	@Override
	public int getPBKDFDerivationMaxPasswordLength() {
		return DerivationConstants.MAXIMUM_PBKDF_PASSWORD_LENGTH;
	}
}
