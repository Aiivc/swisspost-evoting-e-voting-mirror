/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;

/**
 * The Interface BallotBoxRemoveService.
 */
public interface BallotBoxRemoveService {

	/**
	 * Delete ballot boxes.
	 *
	 * @param electionEventId     the election event id
	 * @param ballotBoxesToDelete the ballot boxes to delete
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse deleteBallotBoxes(final String electionEventId, final List<String> ballotBoxesToDelete);

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId the election event id
	 * @param ballotBoxIds    the ballot box ids
	 * @return the checks for bindings data
	 */
	HasBindingsData hasBindings(final String electionEventId, final List<String> ballotBoxIds);

}
