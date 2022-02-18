/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.model.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * The Model Class Role.
 */
@Entity
@Table(name = "ovc_role")
public class Role implements java.io.Serializable {

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_20.
	 */
	private static final int LEN_20 = 20;
	/**
	 * The Constant serialVersionUID.
	 */
	@Transient
	private static final long serialVersionUID = -5400645729924840534L;
	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;
	/**
	 * The name.
	 */
	@Column(name = "name", nullable = false, length = LEN_20)
	private String name;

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
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		final int result = 1;
		return prime * result + ((id == null) ? 0 : id.hashCode());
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
			final Role other = (Role) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
