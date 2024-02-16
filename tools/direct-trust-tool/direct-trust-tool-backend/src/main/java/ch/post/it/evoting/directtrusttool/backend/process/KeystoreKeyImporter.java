/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Map;

import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public class KeystoreKeyImporter {

	private KeystoreKeyImporter() {
		// utility class
	}

	public static byte[] importPublicKeys(final byte[] keystoreBytes, final String password, final Map<Alias, byte[]> componentKeys) {

		try {
			final KeyStore keyStore = KeyStore.getInstance("PKCS12");

			try (final ByteArrayInputStream bais = new ByteArrayInputStream(keystoreBytes)) {
				keyStore.load(bais, password.toCharArray());
			}

			componentKeys.entrySet().stream()
					.filter(componentAndPublicKey -> {
						try {
							return !keyStore.containsAlias(componentAndPublicKey.getKey().get());
						} catch (final KeyStoreException e) {
							throw new KeystoreImportationException(e);
						}
					})
					.forEach(componentAndPublicKey -> saveCertificateInKeyStore(
							componentAndPublicKey.getKey(),
							componentAndPublicKey.getValue(),
							keyStore));

			try (final ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
				keyStore.store(baos, password.toCharArray());
				return baos.toByteArray();
			}
		} catch (IOException | KeyStoreException | NoSuchAlgorithmException | CertificateException e) {
			throw new KeystoreImportationException(e);
		}
	}

	private static void validatePublicKey(final KeyStore keyStore) {

	}

	private static void saveCertificateInKeyStore(final Alias component, final byte[] key, final KeyStore keyStore) {

		try (final ByteArrayInputStream bais = new ByteArrayInputStream(key)) {
			final CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
			final Certificate certificate = certificateFactory.generateCertificate(bais);
			keyStore.setCertificateEntry(component.get(), certificate);

		} catch (final IOException | KeyStoreException | CertificateException e) {
			throw new KeystoreImportationException(e);
		}
	}

	public static class KeystoreImportationException extends RuntimeException {
		public KeystoreImportationException(final Throwable cause) {
			super(cause);
		}
	}
}
