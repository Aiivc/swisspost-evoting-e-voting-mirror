/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;

/**
 * The Interface BallotBoxRemoveProxy.
 */
public interface BallotBoxRemoveProxy {

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	HasBindingsResponse hasBindings(final String electionEventId, final EntitiesToRemove entitiesToRemove);

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the checks for bindings response
	 */
	HasBindingsResponse hasBindingsAll(final String electionEventId);

	/**
	 * Removes the ballot boxes.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse removeBallotBoxes(final String electionEventId, final EntitiesToRemove entitiesToRemove);

	/**
	 * Removes the all ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse removeAllBallotBoxes(final String electionEventId);
}
