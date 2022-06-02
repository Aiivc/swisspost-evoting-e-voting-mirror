/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.domain.configuration;

import java.math.BigInteger;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

public class PrimesMappingPayload implements SignedPayload {
	private final Map<String, Integer> primeMapping;
	private CryptoPrimitivesPayloadSignature signature;

	public PrimesMappingPayload(final Map<String, Integer> primeMapping) {
		this.primeMapping = primeMapping;
	}

	public Map<String, Integer> getPrimeMapping() {
		return ImmutableMap.copyOf(primeMapping);
	}

	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = signature;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		} else if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final PrimesMappingPayload that = (PrimesMappingPayload) o;

		if (this.primeMapping.size() != that.primeMapping.size()) {
			return false;
		}

		return primeMapping.keySet().stream()
				.filter(key -> !that.primeMapping.containsKey(key)).limit(1)
				.count() == 0;
	}

	@Override
	public int hashCode() {
		return Objects.hash(primeMapping);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {

		return ImmutableList.
				of(HashableList.from(primeMapping.entrySet()
						.stream()
						.map(entry -> HashableList.of(HashableString.from(entry.getKey()),
								HashableBigInteger.from(BigInteger.valueOf(entry.getValue()))))
						.collect(Collectors.toList())));

	}
}
