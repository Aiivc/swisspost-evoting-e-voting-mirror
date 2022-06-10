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

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;

@JsonPropertyOrder({ "electionEventId", "ballotBoxId", "ballotBoxPayload", "shufflePayloads" })
public record MixDecryptOnlinePayload(@JsonProperty String electionEventId, @JsonProperty String ballotBoxId,
									  @JsonProperty ControlComponentBallotBoxPayload ballotBoxPayload, @JsonProperty List<ControlComponentShufflePayload> shufflePayloads) {

	@JsonCreator
	public MixDecryptOnlinePayload(
			@JsonProperty(value = "electionEventId", required = true)
			final String electionEventId,
			@JsonProperty(value = "ballotBoxId", required = true)
			final String ballotBoxId,
			@JsonProperty(value = "ballotBoxPayload", required = true)
			final ControlComponentBallotBoxPayload ballotBoxPayload,
			@JsonProperty(value = "shufflePayloads", required = true)
			final List<ControlComponentShufflePayload> shufflePayloads) {
		this.electionEventId = validateUUID(electionEventId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.ballotBoxPayload = ballotBoxPayload;
		this.shufflePayloads = checkNotNull(shufflePayloads);
	}
}
