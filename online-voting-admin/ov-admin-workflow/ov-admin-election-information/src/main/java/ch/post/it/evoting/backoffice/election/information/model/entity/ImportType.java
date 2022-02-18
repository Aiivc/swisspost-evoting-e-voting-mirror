/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

/**
 * The Enum ImportType.
 */
public enum ImportType {

	/**
	 * The dummy.
	 */
	ELECTION_EVENT_JSON("ELECTION_EVENT_JSON");

	/**
	 * The type key word.
	 */
	private String typeKeyWord;

	/**
	 * Instantiates a new import type.
	 *
	 * @param typeKeyWord the type key word
	 */
	ImportType(final String typeKeyWord) {
		setTypeKeyWord(typeKeyWord);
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
