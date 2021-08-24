/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service;

import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;

/**
 * The Interface VotingCardSetProxy.
 */
public interface VotingCardSetProxy {

	/**
	 * Gets the voting card sets with pagination.
	 *
	 * @param electionEventId the election event id
	 * @param paginationInfo  the pagination info
	 * @return the voting card sets with pagination
	 */
	VotingCardSetListResourceWithPagination getVotingCardSetsWithPagination(final String electionEventId, final PaginationInfo paginationInfo);

	/**
	 * Creates the voting card set.
	 *
	 * @param requestData the request data
	 * @return the creates the voting card set response
	 */
	CreateVotingCardSetResponse createVotingCardSet(final CreateUpdateVotingCardSetRequest requestData);

	/**
	 * Gets the voting card sets.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the voting card sets
	 */
	VotingCardSetListResource getVotingCardSets(final String fieldName, final String fieldValue, final String electionEventId);

	/**
	 * Update voting card sets.
	 *
	 * @param requestData     the request data
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the voting card set list resource
	 */
	VotingCardSetListResource updateVotingCardSets(final CreateUpdateVotingCardSetRequest requestData, final String fieldName,
			final String fieldValue, final String electionEventId);
}
