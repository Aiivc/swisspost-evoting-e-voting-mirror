/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Interface BallotLockProxy.
 */
public interface BallotLockProxy {

	/**
	 * Lock ballots.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockBallots(final String electionEventId, final EntitiesToLock entitiesToLock);

	/**
	 * Lock all ballots.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAllBallots(final String electionEventId);
}
