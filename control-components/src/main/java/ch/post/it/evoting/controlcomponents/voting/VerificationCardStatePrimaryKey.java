/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.Serializable;
import java.util.Objects;

public class VerificationCardStatePrimaryKey implements Serializable {

	private String electionEventId;

	private String verificationCardSetId;

	private String verificationCardId;

	public VerificationCardStatePrimaryKey() {
	}

	public VerificationCardStatePrimaryKey(String electionEventId, String verificationCardSetId, String verificationCardId) {
		this.electionEventId = checkNotNull(electionEventId);
		this.verificationCardSetId = checkNotNull(verificationCardSetId);
		this.verificationCardId = checkNotNull(verificationCardId);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		VerificationCardStatePrimaryKey that = (VerificationCardStatePrimaryKey) o;
		return electionEventId.equals(that.electionEventId) && verificationCardSetId.equals(that.verificationCardSetId) && verificationCardId.equals(
				that.verificationCardId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, verificationCardId);
	}

	@Override
	public String toString() {
		return "VerificationCardStatePrimaryKey{" +
				"electionEventId='" + electionEventId + '\'' +
				", verificationCardSetId='" + verificationCardSetId + '\'' +
				", verificationCardId='" + verificationCardId + '\'' +
				'}';
	}
}
