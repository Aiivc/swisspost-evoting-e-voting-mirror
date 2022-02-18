/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * The Class AdministrationBoardMember.
 */
@Entity
@Table(name = "ovc_admin_board_member")
public class AdministrationBoardMember implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 4912300480406498672L;

	/**
	 * The Constant LEN_32.
	 */
	@Transient
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_100.
	 */
	@Transient
	private static final int LEN_100 = 100;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The name.
	 */
	@Column(name = "name", nullable = false, length = LEN_100)
	private String name;

	/**
	 * The order.
	 */
	@Column(name = "position_order", nullable = false)
	private Integer order;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the name.
	 *
	 * @return Returns the name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name.
	 *
	 * @param name The name to set.
	 */
	public void setName(final String name) {
		this.name = name;
	}

	/**
	 * Gets the order.
	 *
	 * @return Returns the order.
	 */
	public Integer getOrder() {
		return order;
	}

	/**
	 * Sets the order.
	 *
	 * @param order The order to set.
	 */
	public void setOrder(final Integer order) {
		this.order = order;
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

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final AdministrationBoardMember other = (AdministrationBoardMember) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
