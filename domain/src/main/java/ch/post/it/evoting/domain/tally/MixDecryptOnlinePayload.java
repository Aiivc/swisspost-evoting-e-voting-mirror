/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;

public record MixDecryptOnlinePayload(String electionEventId, String ballotBoxId,
									  List<ControlComponentBallotBoxPayload> controlComponentBallotBoxPayloads,
									  List<ControlComponentShufflePayload> controlComponentShufflePayloads) {

	public MixDecryptOnlinePayload {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(controlComponentBallotBoxPayloads);
		checkNotNull(controlComponentShufflePayloads);
	}
}
