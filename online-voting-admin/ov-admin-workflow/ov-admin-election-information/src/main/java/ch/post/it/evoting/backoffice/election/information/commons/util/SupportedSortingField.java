/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.util;

/**
 * The Enum SupportedSortingField.
 */
public enum SupportedSortingField {

	/**
	 * The id.
	 */
	ID("id"),

	/**
	 * The title.
	 */
	TITLE("title"),

	/**
	 * The name.
	 */
	NAME("name"),

	/**
	 * The alias.
	 */
	ALIAS("alias"),

	/**
	 * The status.
	 */
	STATUS("status"),

	/**
	 * The modification date.
	 */
	LAST_MODIFIED("lastModified"),

	/**
	 * The type.
	 */
	TYPE("type"),

	/**
	 * The test.
	 */
	TEST("test");

	/**
	 * The field name.
	 */
	private String fieldName;

	/**
	 * Instantiates a new supported sorting field.
	 *
	 * @param fieldName the field name
	 */
	SupportedSortingField(final String fieldName) {
		setFieldName(fieldName);
	}

	/**
	 * Gets the field name.
	 *
	 * @return Returns the fieldName.
	 */
	public String getFieldName() {
		return fieldName;
	}

	/**
	 * Sets the field name.
	 *
	 * @param fieldName The fieldName to set.
	 */
	public void setFieldName(final String fieldName) {
		this.fieldName = fieldName;
	}
}
