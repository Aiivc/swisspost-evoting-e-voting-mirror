/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.domain.ContextIds;

@JsonPropertyOrder({ "contextIds", "nodeId", "hashLongVoteCastCodeShare" })
public class LongVoteCastReturnCodesShareHashResponsePayload {
	@JsonProperty
	private final ContextIds contextIds;

	@JsonProperty
	private final Integer nodeId;

	@JsonProperty
	private final String hashLongVoteCastCodeShare;

	@JsonCreator
	public LongVoteCastReturnCodesShareHashResponsePayload(
			@JsonProperty("contextIds")
			final ContextIds contextIds,
			@JsonProperty("nodeId")
			final Integer nodeId,
			@JsonProperty("hashLongVoteCastCodeShare")
			final String hashLongVoteCastCodeShare) {
		this.contextIds = contextIds;
		this.nodeId = nodeId;
		this.hashLongVoteCastCodeShare = checkNotNull(hashLongVoteCastCodeShare);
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

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesShareHashResponsePayload that = (LongVoteCastReturnCodesShareHashResponsePayload) o;
		return contextIds.equals(that.contextIds) && nodeId.equals(that.nodeId) && hashLongVoteCastCodeShare.equals(that.hashLongVoteCastCodeShare);
	}

	@Override
	public int hashCode() {
		return Objects.hash(contextIds, nodeId, hashLongVoteCastCodeShare);
	}
}
