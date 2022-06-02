/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@JsonDeserialize(using = LongVoteCastReturnCodesSharePayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "longVoteCastReturnCodesShare", "requestId", "signature" })
public class LongVoteCastReturnCodesSharePayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare;

	@JsonProperty
	private final String requestId;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public LongVoteCastReturnCodesSharePayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("longVoteCastReturnCodesShare")
			final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare,
			@JsonProperty("requestId")
			final String requestId,
			@JsonProperty("signature")
			final CryptoPrimitivesPayloadSignature signature) {

		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.longVoteCastReturnCodesShare = checkNotNull(longVoteCastReturnCodesShare);
		this.requestId = checkNotNull(requestId);
		this.signature = checkNotNull(signature);
	}

	/**
	 * Creates an unsigned payload.
	 */
	public LongVoteCastReturnCodesSharePayload(final GqGroup encryptionGroup, final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare, final String requestId) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.longVoteCastReturnCodesShare = checkNotNull(longVoteCastReturnCodesShare);
		this.requestId = checkNotNull(requestId);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public LongVoteCastReturnCodesShare getLongVoteCastReturnCodesShare() {
		return longVoteCastReturnCodesShare;
	}

	public String getRequestId() {
		return requestId;
	}

	@Override
	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(encryptionGroup, longVoteCastReturnCodesShare, HashableString.from(requestId));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesSharePayload that = (LongVoteCastReturnCodesSharePayload) o;
		return encryptionGroup.equals(that.encryptionGroup) &&
				longVoteCastReturnCodesShare.equals(that.longVoteCastReturnCodesShare) &&
				requestId.equals(that.requestId) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, longVoteCastReturnCodesShare, requestId, signature);
	}
}
