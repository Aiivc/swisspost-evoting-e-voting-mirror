/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import ch.post.it.evoting.controlcomponents.voting.BooleanConverter;

@Entity
@Table(name = "BALLOT_BOX_STATE")
public class BallotBoxStateEntity {

	@Id
	private String ballotBoxId;

	@Convert(converter = BooleanConverter.class)
	private boolean mixed = false;

	@Convert(converter = BooleanConverter.class)
	private boolean testBallotBox = false;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	private BallotBoxStateEntity(final String ballotBoxId, final boolean mixed, final boolean testBallotBox) {
		validateUUID(ballotBoxId);

		this.ballotBoxId = ballotBoxId;
		this.mixed = mixed;
		this.testBallotBox = testBallotBox;
	}

	public BallotBoxStateEntity() {
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public boolean isMixed() {
		return mixed;
	}

	public boolean isTestBallotBox() {
		return testBallotBox;
	}

	public static class Builder {

		private String ballotBoxId;
		private boolean mixed = false;
		private boolean testBallotBox = false;

		public Builder() {
			// Do nothing
		}

		public Builder setBallotBoxId(final String ballotBoxId) {
			validateUUID(ballotBoxId);
			this.ballotBoxId = ballotBoxId;
			return this;
		}

		public Builder setMixed(final boolean mixed) {
			this.mixed = mixed;
			return this;
		}

		public void setTestBallotBox(final boolean testBallotBox) {
			this.testBallotBox = testBallotBox;
		}

		public BallotBoxStateEntity build() {
			return new BallotBoxStateEntity(ballotBoxId, mixed, testBallotBox);
		}
	}
}
