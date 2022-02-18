/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service.bean;

import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Class ContestBundle.
 */
public class ContestBundle {

	/**
	 * The contest.
	 */
	private Contest contest;

	/**
	 * Gets the contest.
	 *
	 * @return the contest
	 */
	public Contest getContest() {
		return contest;
	}

	/**
	 * Sets the contest.
	 *
	 * @param contest the new contest
	 */
	public void setContest(final Contest contest) {
		this.contest = contest;
	}

}
