/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;

/**
 * The Interface VotingCardSetsBallotBoxesBindingService.
 */
public interface VotingCardSetsAndBallotBoxesBindingService {

	/**
	 * Gets the not bound voting cards for ballot box.
	 *
	 * @param ballotBoxId              the ballot box id
	 * @param excludedVotingCardSetIds the excluded voting card set ids
	 * @param pageNumber               the page number
	 * @param pageSize                 the page size
	 * @param orderFieldNames          the order field names
	 * @param orderDirections          the order directions
	 * @return the not bound voting cards for ballot box
	 */
	VotingCardSetPage getNotBoundVotingCardsForBallotBox(final String ballotBoxId, final List<String> excludedVotingCardSetIds,
			final Integer pageNumber, final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Bind voting card sets to ballot box.
	 *
	 * @param ballotBoxId      the ballot box id
	 * @param votingCardSetIds the voting card set ids
	 * @return the sets the
	 */
	Set<VotingCardSet> bindVotingCardSetsToBallotBox(final String ballotBoxId, final List<String> votingCardSetIds);

	/**
	 * Unbind voting card sets from ballot box.
	 *
	 * @param ballotBoxId the ballot box id
	 */
	void unbindVotingCardSetsFromBallotBox(final String ballotBoxId);

	/**
	 * Bind ballot box to voting card set.
	 *
	 * @param votingCardSet    the voting card set
	 * @param boundBallotBoxId the bound ballot box id
	 */
	void bindBallotBoxToVotingCardSet(final VotingCardSet votingCardSet, final String boundBallotBoxId);
}
