/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data;

import java.util.Date;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Interface BallotDefaultDataBuilder.
 */
public interface BallotDefaultDataBuilder {

	/**
	 * Builds the ballot.
	 *
	 * @param electionEvent the election event
	 * @param currentDate   the current date
	 * @return the ballot
	 */
	Ballot buildBallot(final ElectionEvent electionEvent, final Date currentDate);
}
