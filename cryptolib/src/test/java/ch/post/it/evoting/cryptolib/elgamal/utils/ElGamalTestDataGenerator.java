/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
package ch.post.it.evoting.cryptolib.elgamal.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

import ch.post.it.evoting.cryptolib.api.elgamal.ElGamalServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.commons.system.OperatingSystem;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalKeyPair;
import ch.post.it.evoting.cryptolib.elgamal.bean.VerifiableElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.configuration.ConfigGroupType;
import ch.post.it.evoting.cryptolib.elgamal.configuration.ElGamalPolicy;
import ch.post.it.evoting.cryptolib.elgamal.service.ElGamalService;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpSubgroup;
import ch.post.it.evoting.cryptolib.primitives.securerandom.configuration.ConfigSecureRandomAlgorithmAndProvider;

/**
 * Utility to generate various types of ElGamal related data needed by tests.
 */
public class ElGamalTestDataGenerator {

	private static ElGamalService elGamalService;

	/**
	 * Retrieves the ElGamal encryption parameters for a pre-generated Zp subgroup.
	 *
	 * @param zpSubgroup the pre-generated Zp subgroup.
	 * @return the ElGamal encryption parameters.
	 * @throws GeneralCryptoLibException if the ElGamal encryption parameters cannot be retrieved.
	 */
	public static ElGamalEncryptionParameters getElGamalEncryptionParameters(final ZpSubgroup zpSubgroup) throws GeneralCryptoLibException {

		return new ElGamalEncryptionParameters(zpSubgroup.getP(), zpSubgroup.getQ(), zpSubgroup.getG());
	}

	/**
	 * Randomly generates an ElGamal key pair for a specified Zp subgroup and of a specified component length.
	 *
	 * @param zpSubgroup the Zp subgroup to which the components of each key to be generated belong.
	 * @param length     the component length of each key to be generated.
	 * @return the generated ElGamal key pair.
	 * @throws GeneralCryptoLibException if the key pair generation process fails.
	 */
	public static ElGamalKeyPair getKeyPair(final ZpSubgroup zpSubgroup, final int length) throws GeneralCryptoLibException {

		final ElGamalEncryptionParameters encryptionParams = new ElGamalEncryptionParameters(zpSubgroup.getP(), zpSubgroup.getQ(), zpSubgroup.getG());

		return getElGamalService().generateKeyPair(encryptionParams, length);
	}

	/**
	 * Creates an instance of {@link VerifiableElGamalEncryptionParameters} from a JSON string.
	 *
	 * @return {@link VerifiableElGamalEncryptionParameters}
	 * @throws GeneralCryptoLibException
	 */
	public static VerifiableElGamalEncryptionParameters getElGamalVerifiableEncryptionParameters() throws GeneralCryptoLibException, IOException {

		final String str;

		try (final BufferedReader reader = new BufferedReader(
				new InputStreamReader(Thread.currentThread().getContextClassLoader().getResourceAsStream("verifiable-encryption-parameters.json")))) {
			str = reader.lines().collect(Collectors.joining());
		}

		return VerifiableElGamalEncryptionParameters.fromJson(str);
	}

	private static ElGamalPolicy getElGamalPolicyForQr2048Group() {

		return new ElGamalPolicy() {
			@Override
			public ConfigGroupType getGroupType() {
				return ConfigGroupType.QR_2048;
			}

			@Override
			public ConfigSecureRandomAlgorithmAndProvider getSecureRandomAlgorithmAndProvider() {

				switch (OperatingSystem.current()) {
				case WINDOWS:
					return ConfigSecureRandomAlgorithmAndProvider.PRNG_SUN_MSCAPI;
				case UNIX:
					return ConfigSecureRandomAlgorithmAndProvider.NATIVE_PRNG_SUN;
				default:
					throw new CryptoLibException("OS not supported");
				}
			}
		};
	}

	/**
	 * @return the ElGamal service used by the functions in the class.
	 * @throws GeneralCryptoLibException if something goes wrong
	 */
	private static ElGamalServiceAPI getElGamalService() {
		if (null == elGamalService) {
			elGamalService = new ElGamalService();
		}

		return elGamalService;
	}
}
