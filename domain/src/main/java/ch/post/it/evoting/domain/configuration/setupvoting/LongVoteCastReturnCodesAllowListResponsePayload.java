/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "nodeId", "electionEventId", "verificationCardSetId" })
public record LongVoteCastReturnCodesAllowListResponsePayload(@JsonProperty int nodeId, @JsonProperty String electionEventId,
															  @JsonProperty String verificationCardSetId) {

	@JsonCreator
	public LongVoteCastReturnCodesAllowListResponsePayload(
			@JsonProperty("nodeId")
			final int nodeId,

			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("verificationCardSetId")
			final String verificationCardSetId) {
		this.nodeId = nodeId;
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
	}
}
