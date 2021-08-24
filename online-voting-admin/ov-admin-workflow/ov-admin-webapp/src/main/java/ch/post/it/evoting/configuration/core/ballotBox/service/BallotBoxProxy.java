/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Interface BallotBoxProxy.
 */
public interface BallotBoxProxy {

	/**
	 * Gets the ballot boxes with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param status          the status (New, Locked, ...)
	 * @param type            the type (Regular or Test)
	 * @param paginationInfo  the pagination info
	 * @return the ballot boxes with pagination
	 */
	BallotBoxListResourceWithPagination getBallotBoxesWithPagination(final String electionEventId, final Status status, final BallotBoxType type,
			final PaginationInfo paginationInfo);

	/**
	 * Creates the ballot box.
	 *
	 * @param requestData the request data
	 * @return the creates the ballot box response
	 */
	CreateBallotBoxResponse createBallotBox(final CreateUpdateBallotBoxRequest requestData);

	/**
	 * Gets the ballot boxes.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballot boxes
	 */
	BallotBoxListResource getBallotBoxes(final String fieldName, final String fieldValue, final String electionEventId);

	/**
	 * Update ballot boxes.
	 *
	 * @param requestData     the request data
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballot box list resource
	 */
	BallotBoxListResource updateBallotBoxes(final CreateUpdateBallotBoxRequest requestData, final String fieldName, final String fieldValue,
			final String electionEventId);
}
