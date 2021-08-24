/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;

/**
 * The Class Tenant.
 */
@Entity
@Table(name = "ovc_tenant")
public class Tenant implements Translatable, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -5927912850027380790L;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_100.
	 */
	private static final int LEN_100 = 100;

	/**
	 * The language tag.
	 */
	@Transient
	private String languageTag;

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
	 * Gets the id.
	 *
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id the id to set
	 */
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * Gets the name.
	 *
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name.
	 *
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Gets the language tag.
	 *
	 * @return the languageTag
	 */
	@Override
	public String getLanguageTag() {
		return languageTag;
	}

	/**
	 * Sets the language tag.
	 *
	 * @param languageTag the languageTag to set
	 */
	@Override
	public void setLanguageTag(String languageTag) {
		this.languageTag = languageTag;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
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

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			Tenant other = (Tenant) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
