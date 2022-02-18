/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.exception;

/**
 * The Class ElectionEventsBallotsBindingException.
 */
public class ElectionEventsAdministrationAuthoritiesBindingException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 5259314958573344876L;

	/**
	 * Instantiates a new election events ballots binding exception.
	 *
	 * @param message the message
	 */
	public ElectionEventsAdministrationAuthoritiesBindingException(final String message) {
		super(message);
	}
}
