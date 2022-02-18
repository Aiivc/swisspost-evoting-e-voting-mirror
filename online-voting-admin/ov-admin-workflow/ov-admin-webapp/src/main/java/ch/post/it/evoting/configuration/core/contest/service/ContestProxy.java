/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service;

import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;

/**
 * The Interface ContestProxy.
 */
public interface ContestProxy {

	/**
	 * Gets the contests with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the contests with pagination
	 */
	ContestListRESTResourceWithPagination getContestsWithPagination(final String electionEventId, final PaginationInfo paginationInfo);

	/**
	 * Creates a contest from request data
	 *
	 * @param requestData the request data
	 * @return the response with the contest creation result
	 */
	CreateContestResponse createContest(final CreateUpdateContestRESTRequest requestData);

	/**
	 * Update contests.
	 *
	 * @param requestData     the request data
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the contest list resource
	 */
	ContestListRESTResource updateContests(final CreateUpdateContestRESTRequest requestData, final String fieldName, final String fieldValue,
			final String electionEventId);

	/**
	 * Gets the contests.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the contests
	 */
	ContestListRESTResource getContests(final String fieldName, final String fieldValue, final String electionEventId);

	ContestListRESTResource updateContestTranslations(CreateUpdateContestRESTRequest requestData, String fieldName, String fieldValue,
			String electionEventId);
}
