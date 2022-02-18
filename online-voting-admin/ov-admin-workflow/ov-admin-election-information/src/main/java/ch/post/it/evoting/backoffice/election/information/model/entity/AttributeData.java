/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "ovc_attribute_data")
public class AttributeData implements Serializable {

	/**
	 * The Constant LEN_2000.
	 */
	private static final int LEN_2000 = 2000;

	/**
	 * The constant serialVersionUID
	 */
	private static final long serialVersionUID = 514027366907703930L;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The attribute.
	 */
	@ManyToOne(cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinColumn(name = "attribute_id")
	private Attribute attribute;

	/**
	 * The extraDataTypeValue.
	 */
	@ManyToOne(cascade = { CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinColumn(name = "extraDataTypeValue_id")
	private ExtraDataTypeValue extraDataTypeValue;

	/**
	 * The value.
	 */
	@Column(name = "value", length = LEN_2000)
	private String value;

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
	 * Gets the value.
	 *
	 * @return the value.
	 */
	public String getValue() {
		return value;
	}

	/**
	 * Sets the value
	 *
	 * @param value the value to set.
	 */
	public void setValue(final String value) {
		this.value = value;
	}

	/**
	 * Gets the attribute id.
	 *
	 * @return the attribute id.
	 */
	public Attribute getAttribute() {
		return attribute;
	}

	/**
	 * Sets the attribute id.
	 *
	 * @param attribute the attribute to set.
	 */
	public void setAttribute(final Attribute attribute) {
		this.attribute = attribute;
	}

	/**
	 * Gets the extraDataTypeValue.
	 *
	 * @return the extraDataTypeValue.
	 */
	public ExtraDataTypeValue getExtraDataTypeValue() {
		return extraDataTypeValue;
	}

	/**
	 * Sets the extraDataTypeValue.
	 *
	 * @param extraDataTypeValue the extraDataTypeValue to set.
	 */
	public void setExtraDataTypeValue(final ExtraDataTypeValue extraDataTypeValue) {
		this.extraDataTypeValue = extraDataTypeValue;
	}

}
