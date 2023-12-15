/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;

public record CreateLVCCShareOutput(GqElement longVoteCastReturnCodeShare, String hashedLongVoteCastReturnCodeShare, int confirmationAttempts) {

	public CreateLVCCShareOutput {
		checkArgument(confirmationAttempts >= 0);
		checkArgument(confirmationAttempts < CreateLVCCShareAlgorithm.MAX_CONFIRMATION_ATTEMPTS);
		checkNotNull(longVoteCastReturnCodeShare);
		checkNotNull(hashedLongVoteCastReturnCodeShare);
	}

}
