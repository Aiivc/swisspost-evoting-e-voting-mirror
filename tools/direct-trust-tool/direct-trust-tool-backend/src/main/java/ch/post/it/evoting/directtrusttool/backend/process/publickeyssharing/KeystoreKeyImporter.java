/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process.publickeyssharing;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.Map;

import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public class KeystoreKeyImporter {

	private KeystoreKeyImporter() {
		// utility class
	}

	public static byte[] importPublicKeys(final byte[] keystoreBytes, final String password, final Map<Alias, Certificate> componentKeys) {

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

	private static void saveCertificateInKeyStore(final Alias component, final Certificate key, final KeyStore keyStore) {
		try {
			keyStore.setCertificateEntry(component.get(), key);
		} catch (final KeyStoreException e) {
			throw new KeystoreImportationException(e);
		}
	}

	public static class KeystoreImportationException extends RuntimeException {
		public KeystoreImportationException(final Throwable cause) {
			super(cause);
		}
	}
}
