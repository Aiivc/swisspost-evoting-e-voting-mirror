/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.domain;

import static ch.post.it.evoting.domain.voting.VotingConstants.MAX_CONFIRMATION_ATTEMPTS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import java.util.Objects;

public class LongVoteCastReturnCodesShareEntityKey {

	private String verificationCardId;
	private int confirmationAttemptId = 0;

	public LongVoteCastReturnCodesShareEntityKey() {
	}

	public LongVoteCastReturnCodesShareEntityKey(final String verificationCardId, final int confirmationAttemptId) {
		this.verificationCardId = validateUUID(verificationCardId);
		this.confirmationAttemptId = confirmationAttemptId;

		checkArgument(confirmationAttemptId >= 0 && confirmationAttemptId < MAX_CONFIRMATION_ATTEMPTS,
				"The confirmation attempt id must be in range [0,%s).", MAX_CONFIRMATION_ATTEMPTS);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesShareEntityKey that = (LongVoteCastReturnCodesShareEntityKey) o;
		return confirmationAttemptId == that.confirmationAttemptId && Objects.equals(verificationCardId, that.verificationCardId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(verificationCardId, confirmationAttemptId);
	}
}
