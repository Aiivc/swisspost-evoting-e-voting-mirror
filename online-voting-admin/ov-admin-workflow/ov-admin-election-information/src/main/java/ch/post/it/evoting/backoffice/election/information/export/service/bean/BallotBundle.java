/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service.bean;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;

/**
 * The Class BallotBundle.
 */
public class BallotBundle {

	/**
	 * The ballot.
	 */
	private Ballot ballot;

	/**
	 * The bound contest bundles.
	 */
	private List<ContestBundle> boundContestBundles;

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
	 * Gets the bound contest bundles.
	 *
	 * @return the bound contest bundles
	 */
	public List<ContestBundle> getBoundContestBundles() {
		return boundContestBundles;
	}

	/**
	 * Sets the bound contest bundles.
	 *
	 * @param boundContestBundles the new bound contest bundles
	 */
	public void setBoundContestBundles(final List<ContestBundle> boundContestBundles) {
		this.boundContestBundles = boundContestBundles;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {

		String id = ballot.getId();
		int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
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

		String id = ballot.getId();

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			BallotBundle other = (BallotBundle) obj;

			if (!id.equals(other.getBallot().getId())) {
				equals = false;
			}
		}

		return equals;
	}

}
