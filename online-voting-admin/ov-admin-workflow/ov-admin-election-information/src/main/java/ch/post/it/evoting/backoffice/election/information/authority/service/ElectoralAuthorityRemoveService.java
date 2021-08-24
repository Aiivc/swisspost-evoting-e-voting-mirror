/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;

/**
 * The Interface ElectoralAuthorityRemoveService.
 */
public interface ElectoralAuthorityRemoveService {

	/**
	 * Delete electoral authorities.
	 *
	 * @param electionEventId              the election event id
	 * @param electoralAuthoritiesToDelete the electoral authorities to delete
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse deleteElectoralAuthorities(final String electionEventId, final List<String> electoralAuthoritiesToDelete);

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId       the election event id
	 * @param electoralAuthorityIds the electoral authority ids
	 * @return the checks for bindings data
	 */
	HasBindingsData hasBindings(final String electionEventId, final List<String> electoralAuthorityIds);

}
