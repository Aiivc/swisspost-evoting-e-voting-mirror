/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.exception;

/**
 * The Class TranslationException.
 */
public class TranslationException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -1242759441772700997L;

	/**
	 * Instantiates a new translation exception.
	 *
	 * @param message the message
	 */
	public TranslationException(final String message) {
		super(message);
	}
}
