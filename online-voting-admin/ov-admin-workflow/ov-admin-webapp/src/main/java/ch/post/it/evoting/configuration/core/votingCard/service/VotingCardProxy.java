/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service;

import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardListResourceWithPagination;

/**
 * The Interface VotingCardProxy.
 */
public interface VotingCardProxy {

	/**
	 * Search voting cards.
	 *
	 * @param electionEventId the election event id
	 * @param searchTerm      the search term
	 * @param paginationInfo  the pagination info
	 * @return the voting card resources
	 */
	VotingCardListResourceWithPagination searchVotingCards(final String electionEventId, final String searchTerm,
			final PaginationInfo paginationInfo);
}
