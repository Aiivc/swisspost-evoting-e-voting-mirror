/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityPage;

/**
 * The Interface ElectoralAuthorityService.
 */
public interface ElectoralAuthorityService {

	/**
	 * Gets the electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the electoral authorities
	 */
	ElectoralAuthorityPage getElectoralAuthorities(final String electionEventId, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Creates the electoral authority.
	 *
	 * @param requestData the request data
	 * @return the creates the electoral authority response
	 */
	CreateElectoralAuthorityResponse createElectoralAuthority(final CreateUpdateElectoralAuthorityRequest requestData);

	/**
	 * Update electoral authority by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the electoral authority data
	 */
	ElectoralAuthorityData updateElectoralAuthorityById(final CreateUpdateElectoralAuthorityRequest requestData, final String id);

	/**
	 * Gets the electoral authority by id.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @return the electoral authority data
	 */
	ElectoralAuthorityData getElectoralAuthorityById(final String electoralAuthorityId);

}
