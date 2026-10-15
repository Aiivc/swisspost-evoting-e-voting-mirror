/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.votingcardmanagement;

import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardState;

public class InvalidVerificationCardStateException extends RuntimeException {

	public InvalidVerificationCardStateException(final String votingCardId, final VerificationCardState state) {
		super(String.format(
				"Verification card not blocked. The current state does not allow to block it. [votingCardId: %s, verificationCardState: %s]",
				votingCardId, state));
	}
}
