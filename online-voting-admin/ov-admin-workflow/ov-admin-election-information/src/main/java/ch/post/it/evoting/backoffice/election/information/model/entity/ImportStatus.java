/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

/**
 * The Enum ImportStatus.
 */
public enum ImportStatus {

	/**
	 * The imported.
	 */
	IMPORTED("IMPORTED"),
	/**
	 * The failed.
	 */
	FAILED("FAILED");

	/**
	 * The status key word.
	 */
	private String statusKeyWord;

	/**
	 * Instantiates a new import status.
	 *
	 * @param statusKeyWord the status key word
	 */
	ImportStatus(final String statusKeyWord) {
		setStatusKeyWord(statusKeyWord);
	}

	/**
	 * Gets the status key word.
	 *
	 * @return Returns the statusKeyWord.
	 */
	public String getStatusKeyWord() {
		return statusKeyWord;
	}

	/**
	 * Sets the status key word.
	 *
	 * @param statusKeyWord The statusKeyWord to set.
	 */
	public void setStatusKeyWord(final String statusKeyWord) {
		this.statusKeyWord = statusKeyWord;
	}
}
