/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;

/**
 * The Interface VotingCardSetRemoveProxy.
 */
public interface VotingCardSetRemoveProxy {

	/**
	 * Removes the voting card sets.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse removeVotingCardSets(final String electionEventId, final EntitiesToRemove entitiesToRemove);

	/**
	 * Removes the all voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @return the removes the entities response
	 */
	RemoveEntitiesResponse removeAllVotingCardSets(final String electionEventId);
}
