/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;

/**
 * The Class ExtraDataTypeValue.
 */
@Entity
@Table(name = "ovc_extra_data_type_value")
public class ExtraDataTypeValue implements Translatable, Serializable, Comparable<ExtraDataTypeValue> {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -3764308814745030249L;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_50.
	 */
	private static final int LEN_50 = 50;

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
	 * The type.
	 */
	@Column(name = "type", nullable = false, length = LEN_50)
	private String type;

	/**
	 * The value.
	 */
	@Column(name = "value", nullable = false, length = LEN_100)
	private String value;

	/**
	 * The value.
	 */
	@Column(name = "key", nullable = false, length = LEN_50)
	private String key;

	/**
	 * The order.
	 */
	@Column(name = "position_order", nullable = false)
	private Integer order;

	/**
	 * The contest id.
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contest_id", nullable = false)
	private Contest contest;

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
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the data value.
	 *
	 * @return the dataValue
	 */
	public String getType() {
		return type;
	}

	/**
	 * Sets the data value.
	 *
	 * @param dataValue the dataValue to set
	 */
	public void setType(final String dataValue) {
		this.type = dataValue;
	}

	public String getKey() {
		return key;
	}

	public void setKey(final String key) {
		this.key = key;
	}

	/**
	 * Gets the data type.
	 *
	 * @return the dataType
	 */
	public String getValue() {
		return value;
	}

	/**
	 * Sets the data type.
	 *
	 * @param value the dataType to set
	 */
	public void setValue(final String value) {
		this.value = value;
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
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final ExtraDataTypeValue other) {
		final Integer otherOrderInt = other.getOrder();
		final Integer thisOrderInt = getOrder();
		return thisOrderInt.compareTo(otherOrderInt);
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
			final ExtraDataTypeValue other = (ExtraDataTypeValue) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
