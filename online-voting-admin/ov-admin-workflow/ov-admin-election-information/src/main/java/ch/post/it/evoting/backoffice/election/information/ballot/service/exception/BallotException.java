/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.exception;

/**
 * The Class BallotException.
 */
public class BallotException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -1798642377578123802L;

	/**
	 * Instantiates a new ballot exception.
	 *
	 * @param message the message
	 */
	public BallotException(final String message) {
		super(message);
	}
}
