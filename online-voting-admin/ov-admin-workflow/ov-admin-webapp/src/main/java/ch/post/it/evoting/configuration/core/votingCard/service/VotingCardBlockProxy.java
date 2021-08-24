/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service;

import ch.post.it.evoting.configuration.core.votingCard.rest.resource.BlockEntitiesResponse;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.EntitiesToBlock;

/**
 * The Interface VotingCardBlockProxy.
 */
public interface VotingCardBlockProxy {

	/**
	 * Block voting cards.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToBlock the entities to block
	 * @return the block entities response
	 */
	BlockEntitiesResponse blockVotingCards(final String electionEventId, final EntitiesToBlock entitiesToBlock);
}
