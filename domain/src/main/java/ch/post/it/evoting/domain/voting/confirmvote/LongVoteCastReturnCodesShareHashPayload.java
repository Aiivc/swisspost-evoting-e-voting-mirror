/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.domain.ContextIds;

@JsonPropertyOrder({ "contextIds", "nodeId", "hashLongVoteCastCodeShare", "requestId" })
public class LongVoteCastReturnCodesShareHashPayload implements SignedPayload {
	@JsonProperty
	private final ContextIds contextIds;

	@JsonProperty
	private final Integer nodeId;

	@JsonProperty
	private final String hashLongVoteCastCodeShare;

	@JsonProperty
	private final String requestId;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public LongVoteCastReturnCodesShareHashPayload(
			@JsonProperty("contextIds")
			final ContextIds contextIds,
			@JsonProperty("nodeId")
			final Integer nodeId,
			@JsonProperty("hashLongVoteCastCodeShare")
			final String hashLongVoteCastCodeShare,
			@JsonProperty("requestId")
			final String requestId,
			@JsonProperty("signature")
			final CryptoPrimitivesPayloadSignature signature) {
		this.contextIds = checkNotNull(contextIds);
		this.nodeId = checkNotNull(nodeId);
		this.hashLongVoteCastCodeShare = checkNotNull(hashLongVoteCastCodeShare);
		this.requestId = checkNotNull(requestId);
		this.signature = checkNotNull(signature);
	}

	public LongVoteCastReturnCodesShareHashPayload(final ContextIds contextIds, final Integer nodeId, final String hashLongVoteCastCodeShare,
			final String requestId) {
		this.contextIds = checkNotNull(contextIds);
		this.nodeId = checkNotNull(nodeId);
		this.hashLongVoteCastCodeShare = checkNotNull(hashLongVoteCastCodeShare);
		this.requestId = requestId;
	}

	public ContextIds getContextIds() {
		return contextIds;
	}

	public String getHashLongVoteCastCodeShare() {
		return hashLongVoteCastCodeShare;
	}

	public Integer getNodeId() {
		return nodeId;
	}

	public String getRequestId() {
		return requestId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesShareHashPayload that = (LongVoteCastReturnCodesShareHashPayload) o;
		return contextIds.equals(that.contextIds) &&
				nodeId.equals(that.nodeId) &&
				hashLongVoteCastCodeShare.equals(that.hashLongVoteCastCodeShare) &&
				requestId.equals(that.requestId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(contextIds, nodeId, hashLongVoteCastCodeShare, requestId);
	}

	@Override
	public CryptoPrimitivesPayloadSignature getSignature() {
		return this.signature;
	}

	@Override
	public void setSignature(CryptoPrimitivesPayloadSignature signature) {
		this.signature = checkNotNull(signature);

	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(contextIds,
				HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(hashLongVoteCastCodeShare),
				HashableString.from(requestId));
	}
}
