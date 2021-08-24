/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;

/**
 * The Interface BallotBoxLockService.
 */
public interface BallotBoxLockService {
	/**
	 * Lock ballot boxes.
	 *
	 * @param electionEventId   the election event id
	 * @param ballotBoxesToLock the ballot boxes to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockBallotBoxes(String electionEventId, List<String> ballotBoxesToLock);

	/**
	 * Unlock ballot boxes.
	 *
	 * @param electionEventId     the election event id
	 * @param ballotBoxesToUnlock the ballot boxes to unlock
	 * @return the unlock entities response
	 */
	UnlockEntitiesResponse unlockBallotBoxes(String electionEventId, List<String> ballotBoxesToUnlock);
}
