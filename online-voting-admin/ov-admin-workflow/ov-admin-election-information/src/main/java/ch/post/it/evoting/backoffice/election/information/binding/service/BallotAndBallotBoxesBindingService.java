/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;

/**
 * The Interface BallotToBallotBoxesBindingService.
 */
public interface BallotAndBallotBoxesBindingService {

	/**
	 * Gets the not bound ballot boxes for ballot.
	 *
	 * @param ballotId             the ballot id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param pageNumber           the page number
	 * @param pageSize             the page size
	 * @param orderFieldNames      the order field names
	 * @param orderDirections      the order directions
	 * @return the not bound ballot boxes for ballot
	 */
	BallotBoxPage getNotBoundBallotBoxesForBallot(final String ballotId, final List<String> excludedBallotBoxIds, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Bind ballot boxes to ballot.
	 *
	 * @param ballotId     the ballot id
	 * @param ballotBoxIds the ballot box ids
	 * @return the sets the
	 */
	Set<BallotBox> bindBallotBoxesToBallot(final String ballotId, final List<String> ballotBoxIds);

	/**
	 * Unbind ballot boxes from ballot.
	 *
	 * @param ballotId the ballot id
	 */
	void unbindBallotBoxesFromBallot(final String ballotId);

	/**
	 * Bind ballot to ballot box.
	 *
	 * @param ballotBox     the ballot box
	 * @param boundBallotId the bound ballot id
	 */
	void bindBallotToBallotBox(final BallotBox ballotBox, final String boundBallotId);
}
