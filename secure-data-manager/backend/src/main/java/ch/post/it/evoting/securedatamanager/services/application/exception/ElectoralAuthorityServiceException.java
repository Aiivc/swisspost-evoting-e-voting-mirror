/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.exception;

public class ElectoralAuthorityServiceException extends RuntimeException {

	private static final long serialVersionUID = 7263023751982893102L;

	public ElectoralAuthorityServiceException(final Throwable cause) {
		super(cause);
	}

	public ElectoralAuthorityServiceException(final String message) {
		super(message);
	}

	public ElectoralAuthorityServiceException(final String message, final Throwable cause) {
		super(message, cause);
	}
}
