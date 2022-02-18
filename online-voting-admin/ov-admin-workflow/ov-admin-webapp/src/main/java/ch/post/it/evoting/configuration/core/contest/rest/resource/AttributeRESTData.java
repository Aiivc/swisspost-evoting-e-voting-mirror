/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the parameters for creating an <tt>Attribute</tt>
 */
public class AttributeRESTData {

	/**
	 * The resource id.
	 */
	private String id;

	/**
	 * The attribute alias
	 */
	private String alias;

	/**
	 * The attribute extraDataType
	 */
	private String extraDataType;

	/**
	 * The extra_data values
	 */
	private List<AttributeExtraDataValueRESTData> attributeExtraDataValues = new ArrayList<>();

	/**
	 * The list of attribute (requests) associated to current attribute
	 */
	private List<AttributeRESTData> children = new ArrayList<>();

	/**
	 * Gets the alias.
	 *
	 * @return Returns the alias.
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias The alias to set.
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the extra data type.
	 *
	 * @return Returns the extra data type.
	 */
	public String getExtraDataType() {
		return extraDataType;
	}

	/**
	 * Sets the extraDataType.
	 *
	 * @param extraDataType The text to set.
	 */
	public void setExtraDataType(final String extraDataType) {
		this.extraDataType = extraDataType;
	}

	/**
	 * Gets the text.
	 *
	 * @return Returns the text.
	 */
	public List<AttributeExtraDataValueRESTData> getAttributeExtraDataValues() {
		return attributeExtraDataValues;
	}

	/**
	 * Sets the text.
	 *
	 * @param attributeExtraDataValues The text to set.
	 */
	public void setAttributeExtraDataValues(final List<AttributeExtraDataValueRESTData> attributeExtraDataValues) {
		this.attributeExtraDataValues = attributeExtraDataValues;
	}

	/**
	 * Gets the text.
	 *
	 * @return Returns the text.
	 */
	public List<AttributeRESTData> getChildren() {
		return children;
	}

	/**
	 * Sets the text.
	 *
	 * @param children The text to set.
	 */
	public void setChildren(final List<AttributeRESTData> children) {
		this.children = children;
	}

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

}
