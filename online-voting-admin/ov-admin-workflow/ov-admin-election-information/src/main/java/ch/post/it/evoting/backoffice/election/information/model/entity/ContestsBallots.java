/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * The Class ContestsBallots.
 */
@Entity
@Table(name = "ovc_contests_ballots")
public class ContestsBallots implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 7413579859071169840L;

	/**
	 * The primary key.
	 */
	@EmbeddedId
	private final ContestsBallotsId primaryKey = new ContestsBallotsId();

	/**
	 * The contest order.
	 */
	@Column(name = "contest_order")
	private Integer contestOrder;

	/**
	 * Gets the primary key.
	 *
	 * @return the primaryKey
	 */
	public ContestsBallotsId getPrimaryKey() {
		return primaryKey;
	}

	/**
	 * Gets the contest order.
	 *
	 * @return the contestOrder
	 */
	public Integer getContestOrder() {
		return contestOrder;
	}

	/**
	 * Sets the contest order.
	 *
	 * @param contestOrder the contestOrder to set
	 */
	public void setContestOrder(final Integer contestOrder) {
		this.contestOrder = contestOrder;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		return getPrimaryKey() == null ? 0 : getPrimaryKey().hashCode();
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
		} else if (Objects.isNull(primaryKey) || Objects.isNull(obj) || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final ContestsBallots other = (ContestsBallots) obj;

			if (!primaryKey.equals(other.primaryKey)) {
				equals = false;
			}
		}

		return equals;
	}

}
