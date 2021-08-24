/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Interface BallotProxy.
 */
public interface BallotProxy {

	/**
	 * Gets the ballots with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the ballots with pagination
	 */
	BallotListResourceWithPagination getBallotsWithPagination(final String electionEventId, final PaginationInfo paginationInfo);

	/**
	 * Creates the ballot.
	 *
	 * @param requestData the request data
	 * @return the creates the ballot response
	 */
	CreateBallotResponse createBallot(final CreateUpdateBallotRequest requestData);

	/**
	 * Update ballots.
	 *
	 * @param requestData the request data
	 * @param fieldName   the field name
	 * @param fieldValue  the field value
	 * @return the ballot list resource
	 */
	BallotListResource updateBallots(final CreateUpdateBallotRequest requestData, final String fieldName, final String fieldValue);

	/**
	 * Gets the ballots.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballots
	 */
	BallotListResource getBallots(final String fieldName, final String fieldValue, final String electionEventId);
}
