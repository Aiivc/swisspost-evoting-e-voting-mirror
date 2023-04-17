/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.common;

public class ConfirmationKeyInvalidException extends RuntimeException {
	public ConfirmationKeyInvalidException(final String message) {
		super(message);
	}
}
