/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.exception;

/**
 * The Class VotingCardSetException.
 */
public class VotingCardSetException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 4873578654323913252L;

	/**
	 * Instantiates a new voting card set exception.
	 *
	 * @param message the message
	 */
	public VotingCardSetException(final String message) {
		super(message);
	}
}
