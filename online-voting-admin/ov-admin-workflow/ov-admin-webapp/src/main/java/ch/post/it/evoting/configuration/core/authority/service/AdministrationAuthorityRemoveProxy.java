/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;

/**
 * The Interface AdministrationAuthorityRemoveProxy.
 */
public interface AdministrationAuthorityRemoveProxy {

	/**
	 * Checks for bindings.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the checks for bindings response
	 */
	HasBindingsResponse hasBindings(final EntitiesToRemove entitiesToRemove);

	/**
	 * Removes the administration authorities.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse removeAdministrationAuthorities(final EntitiesToRemove entitiesToRemove);
}
