/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import java.util.Date;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.data.VotingCardSetDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Class VotingCardSetDefaultDataBuilderImpl.
 */
@Component
public class VotingCardSetDefaultDataBuilderImpl implements VotingCardSetDefaultDataBuilder {

	/**
	 * Builds the voting card set.
	 *
	 * @param electionEvent the election event
	 * @param ballotBox     the ballot box
	 * @param currentDate   the current date
	 * @return the voting card set
	 */
	@Override
	public VotingCardSet buildVotingCardSet(final ElectionEvent electionEvent, final BallotBox ballotBox, final Date currentDate) {

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(PrimaryKeyGenerator.generate());
		votingCardSet.setVerificationCardSetId(PrimaryKeyGenerator.generate());
		votingCardSet.setTitle("Default Voting Card Set Title");
		votingCardSet.setAlias("Default VCS Alias");
		votingCardSet.setDescription("Default Voting Card Set Description");
		votingCardSet.setCreated(currentDate);
		votingCardSet.setLastModified(currentDate);
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setRequestedVotingCardsNumber(2);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setBallotBox(ballotBox);

		return votingCardSet;
	}
}
