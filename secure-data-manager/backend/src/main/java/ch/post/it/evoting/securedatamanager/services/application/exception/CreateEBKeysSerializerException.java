/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.exception;

public class CreateEBKeysSerializerException extends RuntimeException {

	private static final long serialVersionUID = 4330090041872284503L;

	public CreateEBKeysSerializerException(final Throwable cause) {
		super(cause);
	}

	public CreateEBKeysSerializerException(final String message) {
		super(message);
	}

	public CreateEBKeysSerializerException(final String message, final Throwable cause) {
		super(message, cause);
	}
}
