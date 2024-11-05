/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Represents an extracted verification card set.
 *
 * @param verificationCardSetId            vcs_id, the verification card set id. Must be a valid uuid.
 * @param primesMappingTable               pTable, the primes mapping table. Must be non-null.
 * @param longVoteCastReturnCodesAllowList L_lVCC, the long Vote Cast Return Codes allow list. Must be non-null.
 * @param confirmedVerificationCards       the list of {@link ExtractedVerificationCard}. Must be non-null.
 */
public record ExtractedVerificationCardSet(String verificationCardSetId,
										   PrimesMappingTable primesMappingTable,
										   ImmutableList<String> longVoteCastReturnCodesAllowList,
										   ImmutableList<ExtractedVerificationCard> confirmedVerificationCards) implements HashableList {

	public ExtractedVerificationCardSet {
		validateUUID(verificationCardSetId);
		checkNotNull(primesMappingTable);
		checkNotNull(longVoteCastReturnCodesAllowList);
		checkNotNull(confirmedVerificationCards);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(verificationCardSetId),
				primesMappingTable,
				longVoteCastReturnCodesAllowList.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList()),
				HashableList.from(confirmedVerificationCards));
	}

}
