/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service;

import java.util.List;

import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;

/**
 * The Interface AdministrationAuthorityAndElectionEventsBindingProxyService.
 */
public interface AdministrationAuthorityAndElectionEventsBindingProxyService {

	/**
	 * Gets the not bound election events with pagination for administration authority.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @param excludedElectionEventIds  the excluded election event ids
	 * @param paginationInfo            the pagination info
	 * @return the not bound election events with pagination for administration authority
	 */
	ElectionEventListResourceWithPagination getNotBoundElectionEventsWithPaginationForAdministrationAuthority(final String administrationAuthorityId,
			final List<String> excludedElectionEventIds, final PaginationInfo paginationInfo);
}
