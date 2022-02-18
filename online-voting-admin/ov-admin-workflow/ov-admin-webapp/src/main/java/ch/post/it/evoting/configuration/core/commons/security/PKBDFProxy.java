/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import java.util.Base64;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.cryptolib.api.derivation.CryptoAPIDerivedKey;
import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.primitives.derivation.configuration.DerivationPolicy;
import ch.post.it.evoting.cryptolib.primitives.derivation.factory.CryptoKeyDeriverFactory;
import ch.post.it.evoting.cryptolib.primitives.derivation.factory.CryptoPBKDFDeriver;

/**
 * The Class PKBDFProxy.
 */
@Service
public class PKBDFProxy {

	/**
	 * The Constant hexArray.
	 */
	protected static final char[] hexArray = "0123456789ABCDEF".toCharArray();

	/**
	 * The crypto key deriver factory.
	 */
	private static final CryptoKeyDeriverFactory cryptoKeyDeriverFactory = new CryptoKeyDeriverFactory(iterations32Klength128());

	/**
	 * Iterations32 klength128.
	 *
	 * @return the derivation policy
	 */
	private static DerivationPolicy iterations32Klength128() {
		return new PasswordCrypto32Klength128DerivationPolicy();
	}

	/**
	 * Creates the pbkdf.
	 *
	 * @param incomingPassword the incoming password
	 * @param salt             the salt
	 * @return the string
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	public String createPBKDF(final String incomingPassword, final String salt) throws GeneralCryptoLibException {
		if (salt == null || salt.isEmpty()) {
			throw new GeneralCryptoLibException("Salt is null or empty.");
		}
		final byte[] saltedBytes = Base64.getDecoder().decode(salt);
		LogUtil.debug("Length of salt in bits: " + saltedBytes.length * 8);

		final char[] password = incomingPassword.toCharArray();

		final CryptoPBKDFDeriver cryptoPBKDFDeriver = cryptoKeyDeriverFactory.createPBKDFDeriver();

		final CryptoAPIDerivedKey derivedKey;
		try {
			derivedKey = cryptoPBKDFDeriver.deriveKey(password, saltedBytes);
		} catch (final CryptoLibException e) {
			LogUtil.error(e, "Error using Cryptolib");
			throw new GeneralCryptoLibException(e);
		}
		return Base64.getEncoder().encodeToString(derivedKey.getEncoded());
	}

}
