/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;

/**
 * The Interface ElectoralAuthorityLockService.
 */
public interface ElectoralAuthorityLockService {

	/**
	 * Lock electoral authorities.
	 *
	 * @param electionEventId       the election event id
	 * @param electoralAuthorityIds the electoral authorities to lock
	 * @return the lock entities response
	 */
	LockEntitiesResponse lockElectoralAuthorities(final String electionEventId, final List<String> electoralAuthorityIds);
}
