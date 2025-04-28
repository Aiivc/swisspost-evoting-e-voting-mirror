/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;

public class DisputeResolverConfirmedVotesPayload implements SignedPayload {

	private final String electionEventId;
	private final ImmutableList<String> confirmedVerificationCardIds;

	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public DisputeResolverConfirmedVotesPayload(
			@JsonProperty("electionEventId")
			final String electionEventId,
			@JsonProperty("confirmedVerificationCardIds")
			final ImmutableList<String> confirmedVerificationCardIds,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(electionEventId, confirmedVerificationCardIds);
		this.signature = checkNotNull(signature);
	}

	public DisputeResolverConfirmedVotesPayload(final String electionEventId, final ImmutableList<String> confirmedVerificationCardIds) {
		this.electionEventId = validateUUID(electionEventId);
		this.confirmedVerificationCardIds = checkNotNull(confirmedVerificationCardIds);

		checkArgument(!confirmedVerificationCardIds.isEmpty(), "The confirmed verification card ids must not be empty.");
		checkArgument(hasNoDuplicates(confirmedVerificationCardIds), "The confirmed verification card ids must be unique.");
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public ImmutableList<String> getConfirmedVerificationCardIds() {
		return confirmedVerificationCardIds;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return this.signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(electionEventId),
				HashableList.from(confirmedVerificationCardIds.stream()
						.map(HashableString::from)
						.collect(toImmutableList()))
		);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final DisputeResolverConfirmedVotesPayload that = (DisputeResolverConfirmedVotesPayload) o;
		return Objects.equals(electionEventId, that.electionEventId) && Objects.equals(confirmedVerificationCardIds,
				that.confirmedVerificationCardIds) && Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, confirmedVerificationCardIds, signature);
	}
}
