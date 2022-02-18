/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;

/**
 * The Interface ContestLockService.
 */
public interface ContestLockService {

	/**
	 * Lock contests.
	 *
	 * @param electionEventId            the election event id
	 * @param electoralAuthoritiesToLock the electoral authorities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockContests(final String electionEventId, final List<String> electoralAuthoritiesToLock);
}
