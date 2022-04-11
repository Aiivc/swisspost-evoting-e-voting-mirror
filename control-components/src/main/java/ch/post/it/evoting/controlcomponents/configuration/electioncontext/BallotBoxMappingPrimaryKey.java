/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import java.io.Serializable;
import java.util.Objects;

public class BallotBoxMappingPrimaryKey implements Serializable {

	private String ballotBoxId;

	private String electionEventId;

	private String verificationCardSetId;

	public BallotBoxMappingPrimaryKey() {
	}

	public BallotBoxMappingPrimaryKey(final String ballotBoxId, final String electionEventId, final String verificationCardSetId) {
		validateUUID(ballotBoxId);
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		this.ballotBoxId = ballotBoxId;
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		BallotBoxMappingPrimaryKey that = (BallotBoxMappingPrimaryKey) o;
		return ballotBoxId.equals(that.ballotBoxId) && electionEventId.equals(that.electionEventId) && verificationCardSetId.equals(
				that.verificationCardSetId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(ballotBoxId, electionEventId, verificationCardSetId);
	}
}
