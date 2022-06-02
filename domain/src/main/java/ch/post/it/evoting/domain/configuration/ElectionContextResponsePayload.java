/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

@JsonDeserialize(using = ElectionContextResponsePayloadDeserializer.class)
@JsonPropertyOrder({ "nodeId", "electionEventId" })
public record ElectionContextResponsePayload(@JsonProperty int nodeId, @JsonProperty String electionEventId) {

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

}
