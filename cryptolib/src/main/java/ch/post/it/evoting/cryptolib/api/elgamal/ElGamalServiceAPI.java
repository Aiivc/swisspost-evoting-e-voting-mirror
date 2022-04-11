/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
package ch.post.it.evoting.cryptolib.api.elgamal;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalKeyPair;
import ch.post.it.evoting.cryptolib.mathematical.groups.MathematicalGroup;

/**
 * Defines the API offered by the ElGamal service.
 */
public interface ElGamalServiceAPI {

	/**
	 * Generates an ElGamal key pair for the provided encryption parameters.
	 *
	 * @param encryptionParameters information about the group the key pair should be generated for
	 * @param keyCount             how many keys should be generated
	 * @return an ElGamal key pair
	 * @throws GeneralCryptoLibException if the key pair creation did not succeed
	 */
	ElGamalKeyPair generateKeyPair(ElGamalEncryptionParameters encryptionParameters, int keyCount) throws GeneralCryptoLibException;

	/**
	 * Checks whether the parameters of the provided group match the current policy.
	 *
	 * @param group the group to check
	 * @throws IllegalArgumentException if the group does not match the current policy
	 */
	void checkGroupPolicy(MathematicalGroup<?> group);
}
