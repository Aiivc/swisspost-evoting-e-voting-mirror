/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Interface AdministrationAuthorityProxy.
 */
public interface AdministrationAuthorityProxy {

	/**
	 * Gets the administration authorities with pagination.
	 *
	 * @param paginationInfo the pagination info
	 * @return the administration authorities with pagination
	 */
	AdministrationAuthorityListResourceWithPagination getAdministrationAuthoritiesWithPagination(final PaginationInfo paginationInfo);

	/**
	 * Creates the administration authority.
	 *
	 * @param requestData the request data
	 * @return the creates the administration authority response
	 */
	CreateAdministrationAuthorityResponse createAdministrationAuthority(final CreateUpdateAdministrationAuthorityRequest requestData);

	/**
	 * Update administration authorities.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the administration authority list resource
	 */
	AdministrationAuthorityListResource updateAdministrationAuthorities(final CreateUpdateAdministrationAuthorityRequest requestData,
			final String fieldName, final String fieldValue);

	/**
	 * Gets the administration authorities.
	 *
	 * @param fieldName  the field name
	 * @param fieldValue the field value
	 * @return the administration authorities
	 */
	AdministrationAuthorityListResource getAdministrationAuthorities(final String fieldName, final String fieldValue);
}
