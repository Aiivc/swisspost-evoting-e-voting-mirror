/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key for {@link CCRExponentiationProofsVerificationResultEntity}.
 */
public class CCRExponentiationProofsVerificationResultEntityKey implements Serializable {

	private String electionEventId;
	private String verificationCardSetId;
	private int chunkId;

	public CCRExponentiationProofsVerificationResultEntityKey() {
	}

	public CCRExponentiationProofsVerificationResultEntityKey(final String electionEventId, final String verificationCardSetId, final int chunkId) {
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		checkArgument(chunkId >= 0, "The chunkId must be positive.");
		this.chunkId = chunkId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final CCRExponentiationProofsVerificationResultEntityKey that = (CCRExponentiationProofsVerificationResultEntityKey) o;
		return chunkId == that.chunkId && Objects.equals(electionEventId, that.electionEventId)
				&& Objects.equals(verificationCardSetId, that.verificationCardSetId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, chunkId);
	}
}
