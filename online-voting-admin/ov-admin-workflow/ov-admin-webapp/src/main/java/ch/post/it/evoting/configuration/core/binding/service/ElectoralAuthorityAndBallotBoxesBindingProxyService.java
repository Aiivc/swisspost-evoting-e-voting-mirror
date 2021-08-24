/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service;

import java.util.List;

import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Interface ElectoralAuthorityAndBallotBoxesBindingProxyService.
 */
public interface ElectoralAuthorityAndBallotBoxesBindingProxyService {

	/**
	 * Gets the not bound ballot boxes with pagination for electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param paginationInfo       the pagination info
	 * @return the not bound ballot boxes with pagination for electoral authority
	 */
	BallotBoxListResourceWithPagination getNotBoundBallotBoxesWithPaginationForElectoralAuthority(final String electoralAuthorityId,
			final List<String> excludedBallotBoxIds, final PaginationInfo paginationInfo);
}
