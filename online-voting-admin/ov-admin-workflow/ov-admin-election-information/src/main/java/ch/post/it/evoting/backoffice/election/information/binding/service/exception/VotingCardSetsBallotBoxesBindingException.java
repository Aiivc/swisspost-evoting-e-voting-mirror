/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.exception;

/**
 * The Class VotingCardSetsBallotBoxesBindingException.
 */
public class VotingCardSetsBallotBoxesBindingException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -2015807788957263895L;

	/**
	 * Instantiates a new voting card sets ballot boxes binding exception.
	 *
	 * @param message the message
	 */
	public VotingCardSetsBallotBoxesBindingException(final String message) {
		super(message);
	}

}
