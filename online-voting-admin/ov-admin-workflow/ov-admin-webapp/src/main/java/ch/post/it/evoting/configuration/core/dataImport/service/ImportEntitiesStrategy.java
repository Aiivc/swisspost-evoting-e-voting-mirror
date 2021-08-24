/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service;

import java.util.Optional;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;

/**
 * Strategy to apply when importing entities Administration Boards
 */
public interface ImportEntitiesStrategy {

	/**
	 * Returns a request for creating administration boards
	 * <p>
	 * By default there is no strategy , returning an Optional.empty
	 *
	 * @param electionEventId
	 * @param electionEventAlias
	 * @return
	 */
	default Optional<CreateUpdateAdministrationAuthorityRequest> getCreateAdministrationAuthorityRequest(final String electionEventId,
			final String electionEventAlias) {
		return Optional.empty();
	}

	/**
	 * Returns whether an entity has to be locked at the moment they are created
	 */
	default boolean lockEntitiesOnCreation() {
		return false;
	}

}
