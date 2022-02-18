/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.exception;

/**
 * The Class AdministrationAuthorityException.
 */
public class AdministrationAuthorityException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 6105865637799181337L;

	/**
	 * Instantiates a new administration authority exception.
	 *
	 * @param message the message
	 */
	public AdministrationAuthorityException(final String message) {
		super(message);
	}

}
