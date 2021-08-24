/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class AnswerImport.
 */
public class AnswerImport {

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The answer text.
	 */
	private String answerText;

	/**
	 * Gets the answer text.
	 *
	 * @return Returns the answerText.
	 */
	public String getAnswerText() {
		return answerText;
	}

	/**
	 * Sets the answer text.
	 *
	 * @param answerText The answerText to set.
	 */
	public void setAnswerText(final String answerText) {
		this.answerText = answerText;
	}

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
}
