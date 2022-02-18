/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;

/**
 * The Interface ElectionEventLockService.
 */
public interface ElectionEventLockService {

	/**
	 * Lock election events.
	 *
	 * @param electionEventsToLock the election events to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockElectionEvents(final List<String> electionEventsToLock);
}
