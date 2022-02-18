/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;

/**
 * The Interface BallotBoxBuilder.
 */
public interface BallotBoxBuilder {

	/**
	 * Builds the ballot box.
	 *
	 * @return the ballot box
	 */
	BallotBox build();
}
