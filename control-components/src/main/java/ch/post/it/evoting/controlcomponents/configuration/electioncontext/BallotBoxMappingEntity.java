/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "BALLOT_BOX_VERIFICATION_CARD_SET_MAPPING")
@IdClass(BallotBoxMappingPrimaryKey.class)
public class BallotBoxMappingEntity {

	@Id
	private String ballotBoxId;

	@Id
	private String electionEventId;

	@Id
	private String verificationCardSetId;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	private BallotBoxMappingEntity(final String ballotBoxId, final String electionEventId, final String verificationCardSetId) {
		validateUUID(ballotBoxId);
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		this.ballotBoxId = ballotBoxId;
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
	}

	public BallotBoxMappingEntity() {
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public static class Builder {

		private String ballotBoxId;
		private String electionEventId;
		private String verificationCardSetId;

		public Builder() {
			// Do nothing
		}

		public Builder setBallotBoxId(final String ballotBoxId) {
			validateUUID(ballotBoxId);
			this.ballotBoxId = ballotBoxId;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			validateUUID(electionEventId);
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			validateUUID(verificationCardSetId);
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public BallotBoxMappingEntity build() {
			return new BallotBoxMappingEntity(ballotBoxId, electionEventId, verificationCardSetId);
		}
	}
}
