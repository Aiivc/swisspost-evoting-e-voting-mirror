/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;

/**
 * The Interface AdministrationAuthorityLockService.
 */
public interface AdministrationAuthorityLockService {

	/**
	 * Lock administration authorities.
	 *
	 * @param administrationAuthoritiesToLock the administration authorities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockAdministrationAuthorities(final List<String> administrationAuthoritiesToLock);

}
