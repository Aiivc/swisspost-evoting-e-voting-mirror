/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.exception;

/**
 * The Class BallotBoxesElectoralAuthoritiesBindingException.
 */
public class BallotBoxesElectoralAuthoritiesBindingException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 4034406925020794277L;

	/**
	 * Instantiates a new ballot boxes electoral authorities binding exception.
	 *
	 * @param message the message
	 */
	public BallotBoxesElectoralAuthoritiesBindingException(final String message) {
		super(message);
	}
}
