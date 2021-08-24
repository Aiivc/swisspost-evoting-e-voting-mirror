/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.resource.assembly;

import java.io.Serializable;
import java.util.Comparator;

import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;

/**
 * The Class ContestsBallotsSort.
 */
public class ContestsBallotsSort implements Comparator<ContestsBallots>, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 1315695432392106942L;

	/** The Constant OK. */
	// private static final int OK = 2;

	/**
	 * Compares its two arguments for order. Returns a negative integer, zero, or a positive integer as the first argument is less than, equal to, or
	 * greater than the second.
	 *
	 * @param contestOrder1 the contest order 1
	 * @param contestOrder2 the contest order 2
	 * @return the int
	 */
	@Override
	public int compare(final ContestsBallots contestOrder1, final ContestsBallots contestOrder2) {

		if (contestOrder1 == null) {
			if (contestOrder2 == null) {
				return 0;
			}
			return -1;
		} else if (contestOrder2 == null) {
			return 1;
		}

		if (contestOrder1.getContestOrder() == null) {
			if (contestOrder2.getContestOrder() == null) {
				return 0;
			}
			return -1;
		} else if (contestOrder2.getContestOrder() == null) {
			return 1;
		}

		return contestOrder1.getContestOrder().compareTo(contestOrder2.getContestOrder());
	}
}
