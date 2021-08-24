/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToUnlock;

/**
 * The Interface BallotBoxLockProxy.
 */
public interface BallotBoxLockProxy {

	/**
	 * Lock ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockBallotBoxes(final String electionEventId, final EntitiesToLock entitiesToLock);

	/**
	 * Lock all ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAllBallotBoxes(final String electionEventId);

	/**
	 * Unlock ballot boxes.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToUnlock the entities to unlock
	 * @return the unlock entities response
	 */
	UnlockEntitiesResponse unlockBallotBoxes(final String electionEventId, final EntitiesToUnlock entitiesToUnlock);
}
