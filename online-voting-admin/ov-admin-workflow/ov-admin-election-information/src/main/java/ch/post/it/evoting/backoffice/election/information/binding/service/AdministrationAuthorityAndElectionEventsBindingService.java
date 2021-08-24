/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Interface AdministrationAuthorityAndElectionEventsBindingService.
 */
public interface AdministrationAuthorityAndElectionEventsBindingService {

	/**
	 * Gets the not bound election events for administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param excludedElectionEventIds  the excluded election event ids
	 * @param pageNumber                the page number
	 * @param pageSize                  the page size
	 * @param orderFieldNames           the order field names
	 * @param orderDirections           the order directions
	 * @return the not bound election events for administration authority
	 */
	ElectionEventPage getNotBoundElectionEventsForAdministrationAuthority(final String administrationAuthorityId,
			final List<String> excludedElectionEventIds, final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections);

	/**
	 * Bind election events to administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param electionEventIds          the election event ids
	 * @return the sets the
	 */
	Set<ElectionEvent> bindElectionEventsToAdministrationAuthority(final String administrationAuthorityId, final List<String> electionEventIds);

	/**
	 * Unbind election events from administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 */
	void unbindElectionEventsFromAdministrationAuthority(final String administrationAuthorityId);

	/**
	 * Bind administration authority to election event.
	 *
	 * @param electionEvent                  the election event
	 * @param boundAdministrationAuthorityId the bound administration authority id
	 */
	void bindAdministrationAuthorityToElectionEvent(final ElectionEvent electionEvent, final String boundAdministrationAuthorityId);
}
