/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Interface ElectoralAuthorityLockProxy.
 */
public interface ElectoralAuthorityLockProxy {

	/**
	 * Lock electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockElectoralAuthorities(final String electionEventId, final EntitiesToLock entitiesToLock);

	/**
	 * Lock all electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAllElectoralAuthorities(final String electionEventId);

}
