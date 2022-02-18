/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data;

import java.util.Date;

import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Interface VotingCardSetDefaultDataBuilder.
 */
public interface VotingCardSetDefaultDataBuilder {

	/**
	 * Builds the voting card set.
	 *
	 * @param electionEvent the election event
	 * @param ballotBox     the ballot box
	 * @param currentDate   the current date
	 * @return the voting card set
	 */
	VotingCardSet buildVotingCardSet(final ElectionEvent electionEvent, final BallotBox ballotBox, final Date currentDate);
}
