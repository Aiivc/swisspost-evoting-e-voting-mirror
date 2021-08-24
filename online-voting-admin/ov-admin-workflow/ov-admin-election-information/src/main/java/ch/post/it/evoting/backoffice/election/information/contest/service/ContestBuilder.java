/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Interface ContestBuilder.
 */
public interface ContestBuilder {

	/**
	 * Builds the contest.
	 *
	 * @return the contest
	 */
	Contest build();
}
