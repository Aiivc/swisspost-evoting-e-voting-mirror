/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;

/**
 * The Interface AdministrationAuthorityRemoveService.
 */
public interface AdministrationAuthorityRemoveService {

	/**
	 * Checks for bindings.
	 *
	 * @param administrationAuthorityIds the administration authority ids
	 * @return the checks for bindings data
	 */
	HasBindingsData hasBindings(final List<String> administrationAuthorityIds);

	/**
	 * Delete administration authorities.
	 *
	 * @param administrationAuthoritiesToDelete the administration authorities to delete
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse deleteAdministrationAuthorities(final List<String> administrationAuthoritiesToDelete);

}
