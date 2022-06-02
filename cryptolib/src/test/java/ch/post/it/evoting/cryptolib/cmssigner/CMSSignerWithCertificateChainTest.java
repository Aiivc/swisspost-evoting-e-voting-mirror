/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */

package ch.post.it.evoting.cryptolib.cmssigner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.bouncycastle.cms.CMSException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.stores.bean.KeyStoreType;
import ch.post.it.evoting.cryptolib.stores.service.StoresService;

/**
 * Test for FileSigner
 */
class CMSSignerWithCertificateChainTest {

	private static final String P12_FILENAME = "src/test/resources/signingKeyStore.p12";
	private static final String P12_PWD = "test";
	private static final String DATA_CONTENT = "Random data to write into the data file.";

	@TempDir
	Path tempDir;

	private File data;
	private File signature;
	private PrivateKey privateKey;
	private List<Certificate> certificateChain;
	private Certificate certificate;

	@BeforeEach
	public void setUp() throws GeneralSecurityException, IOException, GeneralCryptoLibException {

		// Load keyStore
		final StoresService storesService = new StoresService();
		final KeyStore keyStore = storesService.loadKeyStore(KeyStoreType.PKCS12, new FileInputStream(P12_FILENAME), P12_PWD.toCharArray());

		// Prepare private key, certificate chain and signer certificate
		final Enumeration<String> keyAliases = keyStore.aliases();
		final String keyAlias = keyAliases.nextElement(); // NoSuchElement exception is thrown if there is no alias in the KeyStore
		if (keyAliases.hasMoreElements()) {
			throw new IllegalArgumentException("There should be exactly one private key in the keystore");
		}
		privateKey = (PrivateKey) keyStore.getKey(keyAlias, P12_PWD.toCharArray());
		certificateChain = new ArrayList<>(Arrays.asList(keyStore.getCertificateChain(keyAlias)));
		certificate = keyStore.getCertificate(keyAlias);

		// Prepare imput/output files
		data = tempDir.resolve("data").toFile();
		FileUtils.writeStringToFile(data, DATA_CONTENT, StandardCharsets.UTF_8);
		signature = tempDir.resolve("signature").toFile();
	}

	@Test
	void testSignSelf() throws IOException, CMSException {
		CMSSigner.sign(data, signature, certificate, certificateChain, privateKey);
		try (final InputStream is = new FileInputStream(data)) {
			final Certificate[][] verifiedCertificates = CMSSigner.verify(FileUtils.readFileToByteArray(signature), is);

			assertEquals(verifiedCertificates[0][0], certificate);
		}
	}

	@Test
	void testSignSelfFiles() throws IOException, CMSException {
		CMSSigner.sign(data, signature, certificate, certificateChain, privateKey);
		try (final InputStream is = new FileInputStream(data)) {
			final Certificate[][] verifiedCertificates = CMSSigner.verify(FileUtils.readFileToByteArray(signature), is);
			for (int i = 0; i < verifiedCertificates.length; i++) {
				assertEquals(verifiedCertificates[0][i], certificateChain.get(i));
			}
		}
	}
}
