/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;

/**
 * The Class QuestionImport.
 */
public class AttributeImport {

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The extraDataType
	 */
	private String extraDataType;

	private List<ExtraDataValueImport> extraDataValues;

	/**
	 * The children.
	 */
	private List<AttributeImport> children;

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

	public String getExtraDataType() {
		return extraDataType;
	}

	public void setExtraDataType(final String extraDataType) {
		this.extraDataType = extraDataType;
	}

	public List<ExtraDataValueImport> getExtraDataValues() {
		return extraDataValues;
	}

	public void setExtraDataValues(final List<ExtraDataValueImport> extraDataValues) {
		this.extraDataValues = extraDataValues;
	}

	public List<AttributeImport> getChildren() {
		return children;
	}

	public void setChildren(final List<AttributeImport> children) {
		this.children = children;
	}

}
