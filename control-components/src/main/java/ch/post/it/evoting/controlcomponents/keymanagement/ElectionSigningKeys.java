/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Objects;

/**
 * Election signing keys container.
 */
public record ElectionSigningKeys(PrivateKey privateKey, X509Certificate[] certificateChain) {

	public X509Certificate certificate() {
		return certificateChain[0];
	}

	public PublicKey publicKey() {
		return certificate().getPublicKey();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ElectionSigningKeys that = (ElectionSigningKeys) o;
		return Objects.equals(privateKey, that.privateKey) && Arrays.equals(certificateChain, that.certificateChain);
	}

	@Override
	public int hashCode() {
		int result = Objects.hash(privateKey);
		result = 31 * result + Arrays.hashCode(certificateChain);
		return result;
	}

	@Override
	public String toString() {
		return "ElectionSigningKeys{" +
				"privateKey=" + privateKey +
				", certificateChain=" + Arrays.toString(certificateChain) +
				'}';
	}
}
