/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;

/**
 * The Class Option.
 */
@Entity
@Table(name = "ovc_option")
public class Option implements java.io.Serializable, Translatable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 6949010918689294198L;

	/**
	 * The Constant LEN_15.
	 */
	@Transient
	private static final int LEN_15 = 15;

	/**
	 * The Constant LEN_32.
	 */
	@Transient
	private static final int LEN_32 = 32;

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
	 * The created.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;

	/**
	 * The modified.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_modified_date", nullable = false, length = LEN_15)
	private Date modified;

	/**
	 * The attribute.
	 */
	@ManyToOne(cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinColumn(name = "attribute_id", nullable = true)
	private Attribute attribute;

	@OneToOne(mappedBy = "option", cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH, CascadeType.REMOVE })
	private ElectionRepresentation electionRepresentation;

	public ElectionRepresentation getElectionRepresentation() {
		return electionRepresentation;
	}

	public void setElectionRepresentation(final ElectionRepresentation electionRepresentation) {
		electionRepresentation.setOption(this);
		this.electionRepresentation = electionRepresentation;
	}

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
	 * Gets the created.
	 *
	 * @return Returns the created.
	 */
	public Date getCreated() {
		return new Date(created.getTime());
	}

	/**
	 * Sets the created.
	 *
	 * @param created The created to set.
	 */
	public void setCreated(final Date created) {
		this.created = new Date(created.getTime());
	}

	/**
	 * Gets the modified.
	 *
	 * @return Returns the modified.
	 */
	public Date getModified() {
		return new Date(modified.getTime());
	}

	/**
	 * Sets the modified.
	 *
	 * @param modified The modified to set.
	 */
	public void setModified(final Date modified) {
		this.modified = new Date(modified.getTime());
	}

	/**
	 * Gets the attribute.
	 *
	 * @return the attribute.
	 */
	public Attribute getAttribute() {
		return attribute;
	}

	/**
	 * Sets the attribute.
	 *
	 * @param attribute the attribute to set.
	 */
	public void setAttribute(final Attribute attribute) {
		this.attribute = attribute;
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
	public void setLanguageTag(final String languageTag) {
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
			final Option other = (Option) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
