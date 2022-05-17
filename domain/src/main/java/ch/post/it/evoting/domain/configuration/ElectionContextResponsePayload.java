/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

@JsonDeserialize(using = ElectionContextResponsePayloadDeserializer.class)
@JsonPropertyOrder({ "nodeId", "electionEventId" })
public class ElectionContextResponsePayload {

	@JsonProperty
	private final int nodeId;

	@JsonProperty
	private final String electionEventId;

	@JsonCreator
	public ElectionContextResponsePayload(
			@JsonProperty("nodeId")
			final int nodeId,
			@JsonProperty("electionEventId")
			final String electionEventId) {
		validateUUID(electionEventId);

		this.nodeId = nodeId;
		this.electionEventId = checkNotNull(electionEventId);
	}

	public int getNodeId() {
		return nodeId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ElectionContextResponsePayload that = (ElectionContextResponsePayload) o;
		return nodeId == that.nodeId &&
				electionEventId.equals(that.electionEventId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nodeId, electionEventId);
	}
}
