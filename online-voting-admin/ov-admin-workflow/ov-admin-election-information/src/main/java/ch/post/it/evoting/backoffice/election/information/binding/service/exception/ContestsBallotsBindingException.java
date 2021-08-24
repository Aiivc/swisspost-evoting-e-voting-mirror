/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.exception;

/**
 * The Class ContestsBallotsBinding.
 */
public class ContestsBallotsBindingException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2065414981908873303L;

	/**
	 * Instantiates a new ballots contests binding.
	 *
	 * @param message the message
	 */
	public ContestsBallotsBindingException(final String message) {
		super(message);
	}

}
