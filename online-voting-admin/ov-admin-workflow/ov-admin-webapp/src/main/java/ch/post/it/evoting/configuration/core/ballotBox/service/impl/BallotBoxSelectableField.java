/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

/**
 * The Enum BallotBoxSelectableField.
 */
public enum BallotBoxSelectableField {
	/**
	 * The id.
	 */
	ID("id");

	/**
	 * The field name.
	 */
	private final String fieldName;

	/**
	 * Instantiates a new election event selectable field.
	 *
	 * @param fieldName the field name
	 */
	BallotBoxSelectableField(final String fieldName) {
		this.fieldName = fieldName;
	}

	/**
	 * Gets the by field name.
	 *
	 * @param fieldName the field name
	 * @return the by field name
	 */
	public static BallotBoxSelectableField getByFieldName(final String fieldName) {

		for (final BallotBoxSelectableField field : BallotBoxSelectableField.values()) {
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
