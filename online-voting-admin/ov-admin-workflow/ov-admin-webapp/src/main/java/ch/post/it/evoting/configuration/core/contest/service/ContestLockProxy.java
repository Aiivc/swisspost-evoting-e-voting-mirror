/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Interface ContestLockProxy.
 */
public interface ContestLockProxy {

	/**
	 * Lock contests.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockContests(final String electionEventId, final EntitiesToLock entitiesToLock);

	/**
	 * Lock all contests.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAllContests(final String electionEventId);

}
