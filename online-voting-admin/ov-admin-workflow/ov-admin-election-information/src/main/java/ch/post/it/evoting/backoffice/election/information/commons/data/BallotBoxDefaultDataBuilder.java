/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data;

import java.util.Date;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;

/**
 * The Interface BallotBoxDefaultDataBuilder.
 */
public interface BallotBoxDefaultDataBuilder {

	/**
	 * Builds the ballot box.
	 *
	 * @param electionEvent      the election event
	 * @param electoralAuthority the electoral authority
	 * @param ballot             the ballot
	 * @param currentDate        the current date
	 * @return the ballot box
	 */
	BallotBox buildBallotBox(final ElectionEvent electionEvent, final ElectoralAuthority electoralAuthority, final Ballot ballot,
			final Date currentDate);
}
