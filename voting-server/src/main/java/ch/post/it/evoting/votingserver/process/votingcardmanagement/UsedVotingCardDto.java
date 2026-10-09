/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.votingcardmanagement;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardState;

@JsonPropertyOrder({ "electionEventId", "verificationCardSetId", "verificationCardId", "votingCardId", "verificationCardState",
		"votingCardStateDate" })
public record UsedVotingCardDto(String electionEventId,
                                String verificationCardSetId,
                                String verificationCardId,
                                String votingCardId,
                                VerificationCardState verificationCardState,
                                LocalDateTime votingCardStateDate) {

	public UsedVotingCardDto {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);
		validateUUID(votingCardId);
		checkNotNull(verificationCardState);
		checkNotNull(votingCardStateDate);
	}

}
