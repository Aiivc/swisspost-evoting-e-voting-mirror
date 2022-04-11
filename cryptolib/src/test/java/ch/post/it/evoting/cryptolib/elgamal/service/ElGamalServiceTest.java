/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
package ch.post.it.evoting.cryptolib.elgamal.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Properties;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptolib.api.elgamal.ElGamalServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalKeyPair;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.VerifiableElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.utils.ElGamalTestDataGenerator;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpSubgroup;
import ch.post.it.evoting.cryptolib.mathematical.groups.utils.MathematicalTestDataGenerator;
import ch.post.it.evoting.cryptolib.test.tools.utils.CommonTestDataGenerator;

class ElGamalServiceTest {

	private static final int MIN_NUM_TEST_ELEMENTS = 3;
	private static final int MAX_NUM_TEST_ELEMENTS = 10;

	private static ElGamalEncryptionParameters encryptionParameters;
	private static int numElements;
	private static ElGamalPublicKey publicKey;
	private static ElGamalPrivateKey privateKey;
	private static ElGamalService elGamalService;
	private static ZpSubgroup qr2048Group;
	private static ZpSubgroup invalidGroup;

	@BeforeAll
	static void setUp() throws GeneralCryptoLibException, IOException {

		elGamalService = new ElGamalService();

		final ZpSubgroup zpSubgroup = MathematicalTestDataGenerator.getQrSubgroup();
		encryptionParameters = ElGamalTestDataGenerator.getElGamalEncryptionParameters(zpSubgroup);

		numElements = CommonTestDataGenerator.getInt(MIN_NUM_TEST_ELEMENTS, MAX_NUM_TEST_ELEMENTS);

		final ElGamalKeyPair elGamalKeyPair = elGamalService.generateKeyPair(encryptionParameters, numElements);
		publicKey = elGamalKeyPair.getPublicKeys();
		privateKey = elGamalKeyPair.getPrivateKeys();

		final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		// A group matching the QR_2048 policy.
		qr2048Group = new ObjectMapper().readValue(classLoader.getResource("qr_2048-zpsubgroup.json"), ZpSubgroup.class);
		// A group with an invalid policy.
		invalidGroup = new ZpSubgroup(new BigInteger("3"), new BigInteger("11"), new BigInteger("5"));
	}

	@Test
	void testWhenGenerateKeyPairThenKeysHaveExpectedLengths() {
		assertEquals(publicKey.getKeys().size(), numElements);
		assertEquals(privateKey.getKeys().size(), numElements);
	}

	@Test
	void testWhenSerializeAndDeserializeEncryptionParametersThenOk() throws GeneralCryptoLibException {
		final ElGamalEncryptionParameters deserializedEncryptionParameters = ElGamalEncryptionParameters.fromJson(encryptionParameters.toJson());

		assertEquals(deserializedEncryptionParameters, encryptionParameters);
	}

	@Test
	void testWhenSerializeAndDeserializePublicKeyThenOk() throws GeneralCryptoLibException {
		final ElGamalPublicKey deserializedPublicKey = ElGamalPublicKey.fromJson(publicKey.toJson());

		assertEquals(deserializedPublicKey, publicKey);
	}

	@Test
	void testWhenSerializeAndDeserializePrivateKeyThenOk() throws GeneralCryptoLibException {
		final ElGamalPrivateKey deserializedPrivateKey = ElGamalPrivateKey.fromJson(privateKey.toJson());

		assertEquals(deserializedPrivateKey, privateKey);
	}

	@Test
	void testGroupPolicyValidation() {
		assertDoesNotThrow(() -> elGamalService.checkGroupPolicy(qr2048Group));
	}

	@Test
	void failQR2048GroupPolicyValidation() {
		assertThrows(IllegalArgumentException.class, () -> elGamalService.checkGroupPolicy(invalidGroup));
	}

	@Test
	void generateKeyPair() throws GeneralCryptoLibException {
		final ElGamalKeyPair keypair = elGamalService.generateKeyPair(encryptionParameters, numElements);
		assertEquals(numElements, keypair.getPublicKeys().getKeys().size());
		assertEquals(numElements, keypair.getPrivateKeys().getKeys().size());
	}

	@Test
	void failToGenerateKeyPairWithWrongGroup() {
		final Properties properties = new Properties();
		properties.setProperty("elgamal.grouptype", "QR_3072");
		final ElGamalServiceAPI service = new ElGamalService(properties);

		assertThrows(IllegalArgumentException.class, () -> service.generateKeyPair(encryptionParameters, numElements));
	}

	@Test
	void generateKeyPairFromVerifiableElGamalEncryptionParameters() throws GeneralCryptoLibException, IOException {
		final ElGamalServiceAPI service = new ElGamalService();

		final VerifiableElGamalEncryptionParameters params = ElGamalTestDataGenerator.getElGamalVerifiableEncryptionParameters();

		final ElGamalKeyPair keyPair = service.generateKeyPair(params, numElements);

		assertEquals(numElements, keyPair.getPublicKeys().getKeys().size());
		assertEquals(numElements, keyPair.getPrivateKeys().getKeys().size());
	}

	@Test
	void failToGenerateKeyPairFromVerifiableParamsWithWrongGroup() throws GeneralCryptoLibException, IOException {
		final Properties properties = new Properties();
		properties.setProperty("elgamal.grouptype", "QR_3072");
		final ElGamalServiceAPI service = new ElGamalService(properties);

		// These parameters have a group of type QR_2048
		final VerifiableElGamalEncryptionParameters params = ElGamalTestDataGenerator.getElGamalVerifiableEncryptionParameters();

		assertThrows(IllegalArgumentException.class, () -> service.generateKeyPair(params, numElements));
	}
}
