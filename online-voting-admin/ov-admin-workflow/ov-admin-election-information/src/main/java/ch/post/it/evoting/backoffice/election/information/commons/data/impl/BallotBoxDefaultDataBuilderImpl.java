/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import java.util.Date;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.data.BallotBoxDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotBoxDefaultDataBuilderImpl.
 */
@Component
public class BallotBoxDefaultDataBuilderImpl implements BallotBoxDefaultDataBuilder {

	/**
	 * Builds the ballot box.
	 *
	 * @param electionEvent      the election event
	 * @param electoralAuthority the electoral authority
	 * @param ballot             the ballot
	 * @param currentDate        the current date
	 * @return the ballot box
	 */
	@Override
	public BallotBox buildBallotBox(final ElectionEvent electionEvent, final ElectoralAuthority electoralAuthority, final Ballot ballot,
			final Date currentDate) {

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId(PrimaryKeyGenerator.generate());
		ballotBox.setTitle("Default Ballot Box Title");
		ballotBox.setAlias("Default Ballot Box Alias");
		ballotBox.setDescription("Default Ballot Box Description");
		ballotBox.setTimeZone(electionEvent.getTimeZone());
		ballotBox.setCreated(currentDate);
		ballotBox.setLastModified(currentDate);
		ballotBox.setStatus(Status.NEW);
		ballotBox.setDateFrom(electionEvent.getDateFrom());
		ballotBox.setDateTo(electionEvent.getDateTo());
		ballotBox.setTest(false);
		ballotBox.setElectionEvent(electionEvent);
		ballotBox.setElectoralAuthority(electoralAuthority);
		ballotBox.setBallot(ballot);
		ballotBox.setGracePeriod(electionEvent.getGracePeriod());

		return ballotBox;
	}

}
