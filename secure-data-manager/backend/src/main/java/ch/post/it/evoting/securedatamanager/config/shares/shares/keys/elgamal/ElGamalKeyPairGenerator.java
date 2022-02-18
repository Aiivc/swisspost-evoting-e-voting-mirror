/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.config.shares.shares.keys.elgamal;

import java.security.KeyException;
import java.security.KeyPair;

import ch.post.it.evoting.cryptolib.api.elgamal.ElGamalServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalKeyPair;
import ch.post.it.evoting.securedatamanager.config.shares.shares.keys.KeyPairGenerator;

public final class ElGamalKeyPairGenerator implements KeyPairGenerator {

	private final ElGamalServiceAPI elGamalServiceAPI;

	private final ElGamalEncryptionParameters encryptionParameters;

	private final int subkeyCount;

	public ElGamalKeyPairGenerator(final ElGamalEncryptionParameters encyptionParameters, final int subkeyCount, final ElGamalServiceAPI elGamalServiceAPI) {
		this.encryptionParameters = encyptionParameters;
		this.subkeyCount = subkeyCount;
		this.elGamalServiceAPI = elGamalServiceAPI;
	}

	@Override
	public KeyPair generate() throws KeyException {

		final ElGamalKeyPair generatedKeyPair;
		try {
			generatedKeyPair = elGamalServiceAPI.generateKeyPair(encryptionParameters, subkeyCount);
		} catch (final GeneralCryptoLibException e) {
			throw new KeyException("An error occurred while generating the ElGamal key pair", e);
		}
		return new KeyPair(new ElGamalPublicKeyAdapter(generatedKeyPair.getPublicKeys()),
				new ElGamalPrivateKeyAdapter(generatedKeyPair.getPrivateKeys()));
	}
}
