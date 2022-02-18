/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

public enum BallotBoxType {

	REGULAR("Regular"),

	TEST("Test");

	/**
	 * The type key word.
	 */
	private String typeKeyWord;

	/**
	 * Instantiates a new ballot box type.
	 *
	 * @param typeKeyWord the type key word
	 */
	BallotBoxType(final String typeKeyWord) {
		setTypeKeyWord(typeKeyWord);
	}

	/**
	 * Gets BallotBoxType value from type description
	 *
	 * @param text
	 * @return BallotBoxType value
	 */
	public static BallotBoxType fromString(final String text) {
		for (final BallotBoxType bbType : BallotBoxType.values()) {
			if (bbType.toString().equalsIgnoreCase(text)) {
				return bbType;
			}
		}
		return null;
	}

	/**
	 * Gets the type key word.
	 *
	 * @return Returns the typeKeyWord.
	 */
	public String getTypeKeyWord() {
		return typeKeyWord;
	}

	/**
	 * Sets the type key word.
	 *
	 * @param typeKeyWord The typeKeyWord to set.
	 */
	public void setTypeKeyWord(final String typeKeyWord) {
		this.typeKeyWord = typeKeyWord;
	}
}
