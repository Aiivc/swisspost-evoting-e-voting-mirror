/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Interface ElectionEventLockProxy.
 */
public interface ElectionEventLockProxy {

	/**
	 * Lock election events.
	 *
	 * @param entitiesToLock the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockElectionEvents(final EntitiesToLock entitiesToLock);

}
