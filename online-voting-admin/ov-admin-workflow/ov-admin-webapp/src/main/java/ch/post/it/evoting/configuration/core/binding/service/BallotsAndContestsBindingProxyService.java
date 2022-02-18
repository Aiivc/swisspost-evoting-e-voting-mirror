/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service;

import java.util.List;

import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;

/**
 * The Interface BallotsContestsBindingService.
 */
public interface BallotsAndContestsBindingProxyService {

	/**
	 * Gets the not bound ballots with pagination for contest.
	 *
	 * @param electionEventId    the election event id
	 * @param excludedBallotsIds the excluded ballots ids
	 * @param paginationInfo     the pagination info
	 * @return the not bound ballots with pagination for contest
	 */
	BallotListResourceWithPagination getNotBoundBallotsWithPaginationForContest(final String electionEventId, final List<String> excludedBallotsIds,
			final PaginationInfo paginationInfo);

	/**
	 * Gets the not bound contests with pagination for ballot.
	 *
	 * @param electionEventId     the election event id
	 * @param excludedContestsIds the excluded contests ids
	 * @param paginationInfo      the pagination info
	 * @return the not bound contests with pagination for ballot
	 */
	ContestListRESTResourceWithPagination getNotBoundContestsWithPaginationForBallot(final String electionEventId,
			final List<String> excludedContestsIds, final PaginationInfo paginationInfo);
}
