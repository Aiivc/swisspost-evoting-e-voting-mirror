/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.domain.primarykey;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import java.io.Serializable;
import java.util.Objects;

public class VerificationCardPublicKeyExtendedRawPrimaryKey implements Serializable {
	private String electionEventId;
	private String verificationCardSetId;
	private String verificationCardId;

	public VerificationCardPublicKeyExtendedRawPrimaryKey() {
		// Needed by the repository.
	}

	public VerificationCardPublicKeyExtendedRawPrimaryKey(final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);

		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardId = verificationCardId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final VerificationCardPublicKeyExtendedRawPrimaryKey that = (VerificationCardPublicKeyExtendedRawPrimaryKey) o;
		return this.electionEventId.equals(that.electionEventId) &&
				this.verificationCardSetId.equals(that.verificationCardSetId) &&
				this.verificationCardId.equals(that.verificationCardId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.electionEventId, this.verificationCardSetId, this.verificationCardId);
	}
}
