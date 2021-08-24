/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;

/**
 * The Interface VotingCardSetRemoveService.
 */
public interface VotingCardSetRemoveService {

	/**
	 * Delete voting card sets.
	 *
	 * @param electionEventId        the election event id
	 * @param votingCardSetsToDelete the voting card sets to delete
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse deleteVotingCardSets(String electionEventId, List<String> votingCardSetsToDelete);

}
