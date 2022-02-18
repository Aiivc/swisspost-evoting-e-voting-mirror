/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Interface ElectoralAuthorityProxy.
 */
public interface ElectoralAuthorityProxy {

	/**
	 * Gets the electoral authorities with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the electoral authorities with pagination
	 */
	ElectoralAuthorityListResourceWithPagination getElectoralAuthoritiesWithPagination(final String electionEventId,
			final PaginationInfo paginationInfo);

	/**
	 * Creates the electoral authority.
	 *
	 * @param requestData the request data
	 * @return the creates the electoral authority response
	 */
	CreateElectoralAuthorityResponse createElectoralAuthority(final CreateUpdateElectoralAuthorityRequest requestData);

	/**
	 * Update electoral authorities.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the electoral authority list resource
	 */
	ElectoralAuthorityListResource updateElectoralAuthorities(final CreateUpdateElectoralAuthorityRequest requestData, final String fieldName,
			final String fieldValue);

	/**
	 * Gets the electoral authorities.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the electoral authorities
	 */
	ElectoralAuthorityListResource getElectoralAuthorities(final String fieldName, final String fieldValue, final String electionEventId);
}
