/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.exception;

/**
 * The Class ElectionEventException.
 */
public class ElectionEventException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -3218202958374996496L;

	/**
	 * Instantiates a new election event exception.
	 *
	 * @param message   the message
	 * @param throwable the throwable
	 */
	public ElectionEventException(final String message, final Throwable throwable) {
		super(message, throwable);
	}

	/**
	 * Instantiates a new election event exception.
	 *
	 * @param message the message
	 */
	public ElectionEventException(final String message) {
		super(message);
	}

}
