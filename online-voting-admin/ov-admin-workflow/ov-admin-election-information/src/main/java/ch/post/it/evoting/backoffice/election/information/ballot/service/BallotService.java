/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;

/**
 * The Interface BallotService.
 */
public interface BallotService {

	/**
	 * Gets the ballots.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the ballots
	 */
	BallotPage getBallots(final String electionEventId, final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames,
			final String[] orderDirections);

	/**
	 * Creates the ballot.
	 *
	 * @param requestData the request data
	 * @return the creates the ballot response
	 */
	CreateBallotResponse createBallot(final CreateUpdateBallotRequest requestData);

	/**
	 * Gets the ballot by id.
	 *
	 * @param ballotId the ballot id
	 * @return the ballot by id
	 */
	BallotData getBallotById(final String ballotId);

	/**
	 * Update ballot by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the ballot data
	 */
	BallotData updateBallotById(final CreateUpdateBallotRequest requestData, final String id);
}
