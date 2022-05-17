/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.MixnetInitialPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.MixnetShufflePayload;

@JsonPropertyOrder({ "mixnetInitialPayload", "mixnetShufflePayload" })
public class MixDecryptOnlineResponsePayload {

	@JsonProperty
	private final MixnetInitialPayload mixnetInitialPayload;
	@JsonProperty
	private final MixnetShufflePayload mixnetShufflePayload;

	@JsonCreator
	public MixDecryptOnlineResponsePayload(
			@JsonProperty(value = "mixnetInitialPayload")
			final MixnetInitialPayload mixnetInitialPayload,
			@JsonProperty(value = "mixnetShufflePayload", required = true)
			final MixnetShufflePayload mixnetShufflePayload) {

		checkNotNull(mixnetShufflePayload);
		if (mixnetInitialPayload != null) {
			checkArgument(mixnetInitialPayload.getElectionEventId().equals(mixnetShufflePayload.getElectionEventId()));
			checkArgument(mixnetInitialPayload.getBallotBoxId().equals(mixnetShufflePayload.getBallotBoxId()));
		}
		this.mixnetInitialPayload = mixnetInitialPayload;
		this.mixnetShufflePayload = mixnetShufflePayload;
	}

	public MixnetInitialPayload getMixnetInitialPayload() {
		return mixnetInitialPayload;
	}

	public MixnetShufflePayload getMixnetShufflePayload() {
		return mixnetShufflePayload;
	}
}
