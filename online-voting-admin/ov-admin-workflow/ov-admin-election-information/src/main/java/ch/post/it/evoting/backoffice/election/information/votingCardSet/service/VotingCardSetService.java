/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service;

import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;

/**
 * The Interface VotingCardSetService.
 */
public interface VotingCardSetService {

	/**
	 * Gets the voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @param pageNumber      the page number
	 * @param pageSize        the page size
	 * @param orderFieldNames the order field names
	 * @param orderDirections the order directions
	 * @return the voting card sets
	 */
	VotingCardSetPage getVotingCardSets(final String electionEventId, final Integer pageNumber, final Integer pageSize,
			final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Creates the voting card set.
	 *
	 * @param requestData the request data
	 * @return the creates the voting card set response
	 */
	CreateVotingCardSetResponse createVotingCardSet(final CreateUpdateVotingCardSetRequest requestData);

	/**
	 * Gets the voting card set by id.
	 *
	 * @param votingCardSetId the voting card set id
	 * @return the voting card set by id
	 */
	VotingCardSetData getVotingCardSetById(final String votingCardSetId);

	/**
	 * Update voting card set by id.
	 *
	 * @param requestData the request data
	 * @param id          the id
	 * @return the voting card set data
	 */
	VotingCardSetData updateVotingCardSetById(final CreateUpdateVotingCardSetRequest requestData, final String id);
}
