/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Interface BallotBoxService.
 */
public interface BallotBoxService {

	/**
	 * Gets the ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param status          the status (New, Locked, ...)
	 * @param type            the type (Regular or Test)
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the ballot boxes
	 */
	BallotBoxPage getBallotBoxes(final String electionEventId, final Status status, final BallotBoxType type, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Creates the ballot box.
	 *
	 * @param requestData the request data
	 * @param languageTag the language tag
	 * @return the creates the ballot box response
	 */
	CreateBallotBoxResponse createBallotBox(final CreateUpdateBallotBoxRequest requestData, final String languageTag);

	/**
	 * Gets the ballot box by id.
	 *
	 * @param ballotBoxId the ballot box id
	 * @return the ballot box by id
	 */
	BallotBoxData getBallotBoxById(final String ballotBoxId);

	/**
	 * Update ballot box by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @param languageTag the language tag
	 * @return the ballot box data
	 */
	BallotBoxData updateBallotBoxById(final CreateUpdateBallotBoxRequest requestData, final String id, final String languageTag);
}
