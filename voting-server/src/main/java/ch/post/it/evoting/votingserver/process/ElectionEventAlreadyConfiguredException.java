/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

/**
 * Mapped to {@code 409 CONFLICT}, deliberately distinct from the generic setup-phase refusal mapped to {@code 412 PRECONDITION FAILED}: the
 * payload is typically valid and only the phase is wrong.
 */
public class ElectionEventAlreadyConfiguredException extends RuntimeException {

	public ElectionEventAlreadyConfiguredException(final String message) {
		super(message);
	}

	public ElectionEventAlreadyConfiguredException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
