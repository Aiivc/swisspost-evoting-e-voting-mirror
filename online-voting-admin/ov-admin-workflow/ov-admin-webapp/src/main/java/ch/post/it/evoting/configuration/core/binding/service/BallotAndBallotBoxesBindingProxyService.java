/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service;

import java.util.List;

import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Interface BallotToBallotBoxesBindingProxyService.
 */
public interface BallotAndBallotBoxesBindingProxyService {

	/**
	 * Gets the not bound ballot boxes with pagination for ballot.
	 *
	 * @param ballotId             the ballot id
	 * @param excludedBallotBoxIds the excluded ballot boxe ids
	 * @param paginationInfo       the pagination info
	 * @return the not bound ballot boxes with pagination for ballot
	 */
	BallotBoxListResourceWithPagination getNotBoundBallotBoxesWithPaginationForBallot(final String ballotId, final List<String> excludedBallotBoxIds,
			final PaginationInfo paginationInfo);
}
