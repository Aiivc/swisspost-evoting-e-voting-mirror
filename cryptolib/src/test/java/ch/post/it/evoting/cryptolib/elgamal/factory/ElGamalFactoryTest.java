/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
package ch.post.it.evoting.cryptolib.elgamal.factory;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.configuration.ElGamalPolicy;
import ch.post.it.evoting.cryptolib.elgamal.configuration.ElGamalPolicyFromProperties;

class ElGamalFactoryTest {

	private static ElGamalFactory cryptoElGamalFactory;

	@BeforeAll
	static void setUp() throws GeneralCryptoLibException {

		final BigInteger g = new BigInteger("2");
		final BigInteger q = new BigInteger("11");
		final BigInteger p = new BigInteger("23");

		final int numKeys = 4;

		final ElGamalPolicy cryptoElGamalPolicyImpl = new ElGamalPolicyFromProperties();

		cryptoElGamalFactory = new ElGamalFactory(cryptoElGamalPolicyImpl);

		final ElGamalEncryptionParameters elGamalEncryptionParameters = new ElGamalEncryptionParameters(p, q, g);
	}

	@Test
	void givenFactoryWhenCreateKeyPairGeneratorThenExpectedNumKeys() {
		final CryptoElGamalKeyPairGenerator cryptoElGamalKeyPairGenerator = cryptoElGamalFactory.createCryptoElGamalKeyPairGenerator();

		assertNotNull(cryptoElGamalKeyPairGenerator);
	}

}
