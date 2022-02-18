/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Interface AdministrationAuthorityLockProxy.
 */
public interface AdministrationAuthorityLockProxy {

	/**
	 * Lock administration authorities.
	 *
	 * @param entitiesToLock the entities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAdministrationAuthorities(final EntitiesToLock entitiesToLock);

}
