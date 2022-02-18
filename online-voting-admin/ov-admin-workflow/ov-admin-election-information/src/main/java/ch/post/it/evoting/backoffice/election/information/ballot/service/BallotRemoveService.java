/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;

/**
 * The Interface BallotRemoveService.
 */
public interface BallotRemoveService {

	/**
	 * Delete ballots.
	 *
	 * @param electionEventId the election event id
	 * @param BallotsToDelete the ballots to delete
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse deleteBallots(final String electionEventId, final List<String> BallotsToDelete);

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId the election event id
	 * @param ballotIds       the ballot ids
	 * @return the checks for bindings data
	 */
	HasBindingsData hasBindings(final String electionEventId, final List<String> ballotIds);
}
