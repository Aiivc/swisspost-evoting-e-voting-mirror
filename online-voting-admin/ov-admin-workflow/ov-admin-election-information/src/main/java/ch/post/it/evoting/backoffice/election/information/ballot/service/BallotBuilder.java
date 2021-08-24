/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;

/**
 * The Interface BallotBuilder.
 */
public interface BallotBuilder {

	/**
	 * Builds the.
	 *
	 * @return the ballot
	 */
	Ballot build();
}
