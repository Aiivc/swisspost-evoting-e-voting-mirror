/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import java.util.Date;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.data.BallotDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotDefaultDataBuilderImpl.
 */
@Component
public class BallotDefaultDataBuilderImpl implements BallotDefaultDataBuilder {

	/**
	 * Builds the ballot.
	 *
	 * @param electionEvent the election event
	 * @param currentDate   the current date
	 * @return the ballot
	 */
	@Override
	public Ballot buildBallot(final ElectionEvent electionEvent, final Date currentDate) {

		final Ballot ballot = new Ballot();
		ballot.setId(PrimaryKeyGenerator.generate());
		ballot.setTitle("Default Ballot Title");
		ballot.setAlias("Default Ballot Alias");
		ballot.setDescription("Default Ballot Description");
		ballot.setCreated(currentDate);
		ballot.setLastModified(currentDate);
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);

		return ballot;
	}

}
