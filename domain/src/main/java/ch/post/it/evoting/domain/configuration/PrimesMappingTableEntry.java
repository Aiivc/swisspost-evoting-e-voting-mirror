/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.domain.configuration;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegerOperationsService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVectorElement;

/**
 * Represents an entry, say the i-th entry, of the primes mapping table - pTable.
 *
 * @param actualVotingOption  v<sub>i</sub>, the actual voting option. Must be non-null.
 * @param encodedVotingOption p&#771;<sub>i</sub>, the encoded voting option. Must be non-null.
 */
public record PrimesMappingTableEntry(String actualVotingOption,
									  GqElement encodedVotingOption) implements GroupVectorElement<GqGroup>, HashableList {

	public PrimesMappingTableEntry {
		checkNotNull(actualVotingOption);
		checkNotNull(encodedVotingOption);
		checkArgument(BigIntegerOperationsService.isSmallPrime(encodedVotingOption.getValue()), "The encoded voting option must be a prime.");
		checkArgument(!encodedVotingOption.equals(encodedVotingOption.getGroup().getGenerator()),
				"The encoded voting option must be different from the group generator g.");
	}

	@JsonIgnore
	@Override
	public GqGroup getGroup() {
		return encodedVotingOption.getGroup();
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(
				HashableString.from(actualVotingOption),
				HashableBigInteger.from(encodedVotingOption.getValue()));
	}
}
