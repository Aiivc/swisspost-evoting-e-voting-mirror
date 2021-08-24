/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Interface VotingCardSetBuilder.
 */
public interface VotingCardSetBuilder {

	/**
	 * Builds the voting card set.
	 *
	 * @return the voting card set
	 */
	VotingCardSet build();
}
