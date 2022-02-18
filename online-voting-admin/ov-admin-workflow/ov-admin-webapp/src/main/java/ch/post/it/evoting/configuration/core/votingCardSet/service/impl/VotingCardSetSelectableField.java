/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

/**
 * The Enum VotingCardSetSelectableField.
 */
public enum VotingCardSetSelectableField {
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
	VotingCardSetSelectableField(final String fieldName) {
		this.fieldName = fieldName;
	}

	/**
	 * Gets the by field name.
	 *
	 * @param fieldName the field name
	 * @return the by field name
	 */
	public static VotingCardSetSelectableField getByFieldName(final String fieldName) {

		for (final VotingCardSetSelectableField field : VotingCardSetSelectableField.values()) {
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
