/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;

/**
 * The Interface BallotLockService.
 */
public interface BallotLockService {

	/**
	 * Lock ballots.
	 *
	 * @param electionEventId the election event id
	 * @param ballotsToLock   the ballots to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockBallots(final String electionEventId, final List<String> ballotsToLock);

}
