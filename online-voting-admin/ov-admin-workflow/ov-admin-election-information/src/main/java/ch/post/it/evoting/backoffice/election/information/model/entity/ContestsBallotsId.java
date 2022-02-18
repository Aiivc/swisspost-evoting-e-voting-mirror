/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.ManyToOne;

/**
 * The Class ContestsBallotsId.
 */
public class ContestsBallotsId implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -4643740589501890059L;

	/**
	 * The contest.
	 */
	@ManyToOne
	private Contest contest;

	/**
	 * The ballot.
	 */
	@ManyToOne
	private Ballot ballot;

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
	 * @param contest the contest to set
	 */
	public void setContest(final Contest contest) {
		this.contest = contest;
	}

	/**
	 * Gets the ballot.
	 *
	 * @return the ballot
	 */
	public Ballot getBallot() {
		return ballot;
	}

	/**
	 * Sets the ballot.
	 *
	 * @param ballot the ballot to set
	 */
	public void setBallot(final Ballot ballot) {
		this.ballot = ballot;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {

			final ContestsBallotsId other = (ContestsBallotsId) obj;

			if (contest == null) {
				if (other.contest != null) {
					equals = false;
				}
			} else if (!contest.equals(other.contest)) {
				equals = false;
			}

			if (ballot == null) {
				if (other.ballot != null) {
					equals = false;
				}
			} else if (!ballot.equals(other.ballot)) {
				equals = false;
			}
		}
		return equals;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((ballot == null) ? 0 : ballot.hashCode());
		result = prime * result + ((contest == null) ? 0 : contest.hashCode());
		return result;
	}
}
