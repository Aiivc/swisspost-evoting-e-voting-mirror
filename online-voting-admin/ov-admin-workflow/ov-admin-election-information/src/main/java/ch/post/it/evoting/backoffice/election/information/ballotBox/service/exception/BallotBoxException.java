/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.exception;

/**
 * The Class BallotBoxException.
 */
public class BallotBoxException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 3387827398488586998L;

	/**
	 * Instantiates a new ballot box exception.
	 *
	 * @param message the message
	 */
	public BallotBoxException(final String message) {
		super(message);
	}
}
