/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

/**
 * The Enum AdministrationAuthoritySelectableField.
 */
public enum AdministrationAuthoritySelectableField {
	/**
	 * The id.
	 */
	ID("id");

	/**
	 * The field name.
	 */
	private final String fieldName;

	/**
	 * Instantiates a new administration authority selectable field.
	 *
	 * @param fieldName the field name
	 */
	AdministrationAuthoritySelectableField(final String fieldName) {
		this.fieldName = fieldName;
	}

	/**
	 * Gets the by field name.
	 *
	 * @param fieldName the field name
	 * @return the by field name
	 */
	public static AdministrationAuthoritySelectableField getByFieldName(final String fieldName) {
		for (AdministrationAuthoritySelectableField field : AdministrationAuthoritySelectableField.values()) {
			if (field.getFieldName().equals(fieldName)) {
				return field;
			}
		}
		return null;
	}

	/**
	 * Gets the field name.
	 *
	 * @return Returns the fieldName.
	 */
	public String getFieldName() {
		return fieldName;
	}
}
