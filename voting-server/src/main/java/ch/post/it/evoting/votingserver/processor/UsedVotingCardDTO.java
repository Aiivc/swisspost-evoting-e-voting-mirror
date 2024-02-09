/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;

public record UsedVotingCardDTO(String electionEventId, String verificationCardSetId, String verificationCardId, String votingCardId,
								VerificationCardState votingCardState, LocalDateTime votingCardStateDate) {

	public UsedVotingCardDTO {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);
		validateUUID(votingCardId);
		checkNotNull(votingCardState);
		checkNotNull(votingCardStateDate);
	}

}
