/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@JsonPropertyOrder({ "electionEventId", "verificationCardSetId", "longVoteCastReturnCodesAllowList", "signature" })
public class LongVoteCastReturnCodesAllowListPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String verificationCardSetId;

	@JsonProperty
	private final List<String> longVoteCastReturnCodesAllowList;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public LongVoteCastReturnCodesAllowListPayload(
			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("verificationCardSetId")
			final String verificationCardSetId,

			@JsonProperty("longVoteCastReturnCodesAllowList")
			final List<String> longVoteCastReturnCodesAllowList,

			@JsonProperty("signature")
			final CryptoPrimitivesPayloadSignature signature) {

		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.longVoteCastReturnCodesAllowList = checkNotNull(longVoteCastReturnCodesAllowList);
		this.signature = checkNotNull(signature);
	}

	public LongVoteCastReturnCodesAllowListPayload(final String electionEventId, final String verificationCardSetId,
			final List<String> longVoteCastReturnCodesAllowList) {
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.longVoteCastReturnCodesAllowList = checkNotNull(longVoteCastReturnCodesAllowList);
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public List<String> getLongVoteCastReturnCodesAllowList() {
		return longVoteCastReturnCodesAllowList;
	}

	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		final List<HashableString> hashableLongVoteCastReturnCodesAllowList = longVoteCastReturnCodesAllowList.stream()
				.map(HashableString::from)
				.collect(Collectors.toList());

		return ImmutableList.of(HashableString.from(electionEventId), HashableString.from(verificationCardSetId),
				HashableList.from(hashableLongVoteCastReturnCodesAllowList));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesAllowListPayload that = (LongVoteCastReturnCodesAllowListPayload) o;
		return electionEventId.equals(that.electionEventId) &&
				verificationCardSetId.equals(that.verificationCardSetId) &&
				longVoteCastReturnCodesAllowList.equals(that.longVoteCastReturnCodesAllowList)
				&& Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, longVoteCastReturnCodesAllowList, signature);
	}
}
