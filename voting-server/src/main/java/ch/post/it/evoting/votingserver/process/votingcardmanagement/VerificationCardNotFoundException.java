/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.votingcardmanagement;

public class VerificationCardNotFoundException extends RuntimeException {

	public VerificationCardNotFoundException(final String message) {
		super(message);
	}

}
