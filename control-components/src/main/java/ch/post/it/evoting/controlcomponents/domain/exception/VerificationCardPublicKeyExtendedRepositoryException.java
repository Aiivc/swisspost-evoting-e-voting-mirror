/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.controlcomponents.domain.exception;

public class VerificationCardPublicKeyExtendedRepositoryException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public VerificationCardPublicKeyExtendedRepositoryException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
