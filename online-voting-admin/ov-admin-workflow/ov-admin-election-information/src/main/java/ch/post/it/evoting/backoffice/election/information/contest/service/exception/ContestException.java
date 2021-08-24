/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.exception;

/**
 * The Class ContestException.
 */
public class ContestException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 1439639611083684227L;

	/**
	 * Instantiates a new contest exception.
	 *
	 * @param message the message
	 */
	public ContestException(final String message) {
		super(message);
	}
}
