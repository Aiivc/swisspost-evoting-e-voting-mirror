/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service;

import java.util.List;

import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;

/**
 * The Interface VotingCardSetsBallotBoxesBindingProxyService.
 */
public interface VotingCardSetsAndBallotBoxesBindingProxyService {

	/**
	 * Gets the not bound voting card sets for ballot box.
	 *
	 * @param ballotBoxId              the ballot box id
	 * @param excludedVotingCardSetIds the excluded voting card set ids
	 * @param paginationInfo           the pagination info
	 * @return the not bound voting card sets for ballot box
	 */
	VotingCardSetListResourceWithPagination getNotBoundVotingCardSetsForBallotBox(final String ballotBoxId,
			final List<String> excludedVotingCardSetIds, final PaginationInfo paginationInfo);
}
