/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service.crypto;

import static java.time.LocalDate.now;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.cryptoprimitives.signing.DigitalSignatureFactory;
import ch.post.it.evoting.cryptoprimitives.signing.DigitalSignatures;
import ch.post.it.evoting.cryptoprimitives.signing.GenKeysAndCertOutput;
import ch.post.it.evoting.cryptoprimitives.signing.GenKeysAndCertService;

public final class KeystoreFilesCreator {

	private static final RandomService randomService = new RandomService();

	private KeystoreFilesCreator() {
		// utility class should not be instantiated
	}

	public static void create(final String keystoreLocation, final String keystorePasswordLocation, final String alias) {
		try {
			final String password = randomService.genRandomBase64String(20);
			final KeyStore keystore = createKeystore(password, alias);

			try (final FileOutputStream fosPassword = new FileOutputStream(keystorePasswordLocation);
					final FileOutputStream fosKeystore = new FileOutputStream(keystoreLocation)) {

				fosPassword.write(password.getBytes(StandardCharsets.UTF_8));
				keystore.store(fosKeystore, password.toCharArray());
			}
		} catch (final Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static KeyStore createKeystore(final String password, final String alias)
			throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException {

		final GenKeysAndCertOutput keyAndCertificate = generatePrivateKeyAndCertificate();
		final KeyStore keyStore = KeyStore.getInstance("JKS");
		keyStore.load(null, password.toCharArray());
		keyStore.setKeyEntry(alias, keyAndCertificate.getPrivateKey(), "".toCharArray(), new Certificate[] { keyAndCertificate.getCertificate() });

		createEntriesForOtherComponents(keyStore, alias);

		return keyStore;
	}

	private static void createEntriesForOtherComponents(final KeyStore keyStore, final String excludedAlias) {
		Stream.of(Alias.values()).filter(alias -> !alias.get().equals(excludedAlias)).forEach(alias -> {
			final GenKeysAndCertOutput keyAndCertificate = generatePrivateKeyAndCertificate();
			try {
				keyStore.setKeyEntry(alias.get(), keyAndCertificate.getPrivateKey(), "".toCharArray(),
						new Certificate[] { keyAndCertificate.getCertificate() });
			} catch (KeyStoreException e) {
				throw new RuntimeException(e);
			}
		});
	}

	private static GenKeysAndCertOutput generatePrivateKeyAndCertificate() {
		final DigitalSignatures factory = DigitalSignatureFactory.getInstance();
		final GenKeysAndCertService digitalSignatures = factory.createGenKeysAndCertService(
				AuthorityInformation.builder().setCountry("dummy-C").setCommonName("dummy-Cn").setOrganisation("dummy-O").setLocality("dummy-L")
						.setState("dummy-St").build());
		return digitalSignatures.genKeysAndCert(now(), now().plusDays(1));
	}
}
