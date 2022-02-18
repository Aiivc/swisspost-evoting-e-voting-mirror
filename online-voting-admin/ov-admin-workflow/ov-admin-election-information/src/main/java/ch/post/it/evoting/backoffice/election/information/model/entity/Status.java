/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

/**
 * The Enum ElectionEventStatus.
 */
public enum Status {

	/**
	 * The new.
	 */
	NEW("New"),
	/**
	 * The locked status.
	 */
	LOCKED("Locked"),
	/**
	 * The closed status.
	 */
	CLOSED("Closed"),
	/**
	 * The mixed status.
	 */
	MIXED("Mixed");

	/**
	 * The status key word.
	 */
	private String statusKeyWord;

	/**
	 * Instantiates a new election event status.
	 *
	 * @param statusKeyWord the status key word
	 */
	Status(final String statusKeyWord) {
		setStatusKeyWord(statusKeyWord);
	}

	/**
	 * Gets Status value from status description
	 *
	 * @param text
	 * @return Status value
	 */
	public static Status fromString(final String text) {
		for (final Status s : Status.values()) {
			if (s.toString().equalsIgnoreCase(text)) {
				return s;
			}
		}
		return null;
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
