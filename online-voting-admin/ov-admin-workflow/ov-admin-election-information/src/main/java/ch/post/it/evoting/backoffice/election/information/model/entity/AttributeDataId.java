/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.ManyToOne;

public class AttributeDataId implements Serializable {

	/**
	 * The Constant serialVersionUID
	 */
	private static final long serialVersionUID = -8945749592275494034L;

	/**
	 * The attribute.
	 */
	@ManyToOne
	private Attribute attribute;

	/**
	 * The extraDataTypeValue.
	 */
	@ManyToOne
	private ExtraDataTypeValue extraDataTypeValue;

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
