/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.cryptoprimitives.signing.GenKeysAndCert;
import ch.post.it.evoting.cryptoprimitives.signing.KeysAndCert;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureFactory;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public class KeystoreCreator {
	private static final int PASSWORD_LENGTH = 32;
	private final LocalDate validFrom;
	private final LocalDate validUntil;
	private final GenKeysAndCert genKeysAndCertService;
	private final Random random;
	private final Alphabet base64Alphabet;

	public KeystoreCreator(final LocalDate validUntil, final AuthorityInformation authorityInformation) {
		checkNotNull(validUntil);
		checkNotNull(authorityInformation);

		this.validFrom = LocalDate.now();

		checkArgument(validUntil.isAfter(validFrom));

		this.validUntil = validUntil;
		final SignatureFactory signatureFactory = SignatureFactory.getInstance();
		this.genKeysAndCertService = signatureFactory.createGenKeysAndCert(authorityInformation);
		this.random = RandomFactory.createRandom();
		this.base64Alphabet = Base64Alphabet.getInstance();
	}

	public Output generateKeyStore(final Alias component) {
		try (final ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			final String password = random.genRandomString(PASSWORD_LENGTH, base64Alphabet);
			final KeyStore keyStore = KeyStore.getInstance("PKCS12");
			keyStore.load(null, password.toCharArray());
			final Optional<KeysAndCert> keysAndCert = generateKeyAndCert(component);
			keysAndCert.ifPresent(k -> writeEntryToKeystore(component, k, keyStore));
			keyStore.store(baos, password.toCharArray());

			return new Output(
					baos.toByteArray(),
					password,
					keysAndCert
							.map(KeysAndCert::certificate)
							.map(KeystoreCreator::encodeCertificate)
							.orElse(null)
			);

		} catch (final CertificateException | KeyStoreException | IOException | NoSuchAlgorithmException e) {
			throw new KeystoreCreationException(e);
		}
	}

	private Optional<KeysAndCert> generateKeyAndCert(final Alias component) {
		if (component.hasPrivateKey()) {
			return Optional.of(genKeysAndCertService.genKeysAndCert(validFrom, validUntil));
		}
		return Optional.empty();
	}

	private static void writeEntryToKeystore(final Alias component, final KeysAndCert k, final KeyStore keyStore) {
		try {
			keyStore.setKeyEntry(component.get(), k.privateKey(), "".toCharArray(), new Certificate[] { k.certificate() });
		} catch (final KeyStoreException e) {
			throw new KeystoreCreationException(e);
		}
	}

	private static byte[] encodeCertificate(final Certificate certificate) {
		try {
			return certificate.getEncoded();
		} catch (final CertificateEncodingException e) {
			throw new KeystoreCreationException(e);
		}
	}

	public record Output(byte[] keyStore, String password, byte[] publicKey) {
		@Override
		public boolean equals(final Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()) {
				return false;
			}
			final Output output = (Output) o;
			return Arrays.equals(keyStore, output.keyStore) && Objects.equals(password, output.password) && Arrays.equals(
					publicKey, output.publicKey);
		}

		@Override
		public int hashCode() {
			int result = Objects.hash(password);
			result = 31 * result + Arrays.hashCode(keyStore);
			result = 31 * result + Arrays.hashCode(publicKey);
			return result;
		}

		@Override
		public String toString() {
			return "Output{" +
					"keyStore=" + Arrays.toString(keyStore) +
					", password='" + password + '\'' +
					", publicKey=" + Arrays.toString(publicKey) +
					'}';
		}
	}

	public static class KeystoreCreationException extends RuntimeException {
		public KeystoreCreationException(final Throwable cause) {
			super(cause);
		}
	}
}
