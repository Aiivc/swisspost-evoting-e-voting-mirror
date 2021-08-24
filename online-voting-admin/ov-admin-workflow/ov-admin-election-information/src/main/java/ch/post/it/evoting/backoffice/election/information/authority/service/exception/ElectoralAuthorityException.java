/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.exception;

/**
 * The Class ElectoralAuthorityException.
 */
public class ElectoralAuthorityException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2260416459816569989L;

	/**
	 * Instantiates a new electoral authority exception.
	 *
	 * @param message the message
	 */
	public ElectoralAuthorityException(final String message) {
		super(message);
	}

}
