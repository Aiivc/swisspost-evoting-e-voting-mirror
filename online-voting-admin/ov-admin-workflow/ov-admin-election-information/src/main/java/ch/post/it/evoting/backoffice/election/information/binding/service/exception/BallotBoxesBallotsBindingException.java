/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.exception;

/**
 * The Class BallotBoxesBallotsBindingException.
 */
public class BallotBoxesBallotsBindingException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2645166115340571940L;

	/**
	 * Instantiates a new ballot boxes ballots binding exception.
	 *
	 * @param message the message
	 */
	public BallotBoxesBallotsBindingException(final String message) {
		super(message);
	}

}
