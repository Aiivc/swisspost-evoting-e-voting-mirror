/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;

/**
 * The Interface AdministrationAuthorityService.
 */
public interface AdministrationAuthorityService {

	/**
	 * Gets the administration authorities.
	 *
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the administration authorities
	 */
	AdministrationAuthorityPage getAdministrationAuthorities(final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections);

	/**
	 * Creates the administration authority.
	 *
	 * @param requestData the request data
	 * @return the creates the administration authority response
	 */
	CreateAdministrationAuthorityResponse createAdministrationAuthority(final CreateUpdateAdministrationAuthorityRequest requestData);

	/**
	 * Update administration authority by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the administration authority data
	 */
	AdministrationAuthorityData updateAdministrationAuthorityById(final CreateUpdateAdministrationAuthorityRequest requestData, final String id);

	/**
	 * Gets the administration authority by id.
	 *
	 * @param administrationAuthorityId the administration authority id
	 * @return the administration authority by id
	 */
	AdministrationAuthorityData getAdministrationAuthorityById(final String administrationAuthorityId);
}
