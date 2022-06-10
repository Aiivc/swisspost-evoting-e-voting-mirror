/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;

public record MixDecryptOnlineResponsePayload(ControlComponentBallotBoxPayload controlComponentBallotBoxPayload,
											  ControlComponentShufflePayload controlComponentShufflePayload) {

	public MixDecryptOnlineResponsePayload {

		checkNotNull(controlComponentShufflePayload);
		if (controlComponentBallotBoxPayload != null) {
			checkArgument(controlComponentBallotBoxPayload.getElectionEventId().equals(controlComponentShufflePayload.getElectionEventId()));
			checkArgument(controlComponentBallotBoxPayload.getBallotBoxId().equals(controlComponentShufflePayload.getBallotBoxId()));
		}
	}

}
