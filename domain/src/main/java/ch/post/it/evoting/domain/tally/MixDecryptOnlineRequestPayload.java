/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;

@JsonPropertyOrder({ "electionEventId", "ballotBoxId", "nodeId", "shufflePayloads" })
public record MixDecryptOnlineRequestPayload(@JsonProperty String electionEventId, @JsonProperty String ballotBoxId, @JsonProperty int nodeId,
											 @JsonProperty List<ControlComponentShufflePayload> shufflePayloads) {

	@JsonCreator
	public MixDecryptOnlineRequestPayload(
			@JsonProperty(value = "electionEventId", required = true)
			final String electionEventId,
			@JsonProperty(value = "ballotBoxId", required = true)
			final String ballotBoxId,
			@JsonProperty(value = "nodeId", required = true)
			final int nodeId,
			@JsonProperty(value = "shufflePayloads", required = true)
			final List<ControlComponentShufflePayload> shufflePayloads) {
		this.electionEventId = validateUUID(electionEventId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.nodeId = nodeId;
		this.shufflePayloads = checkNotNull(ImmutableList.copyOf(shufflePayloads));
	}

	@Override
	public List<ControlComponentShufflePayload> shufflePayloads() {
		return ImmutableList.copyOf(shufflePayloads);
	}
}
