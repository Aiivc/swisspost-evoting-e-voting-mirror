/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The entity representing a ballot data that contains the ballot json and ballotTexts json.
 */
@Entity
@Table(name = "BALLOT_DATA")
public class BallotDataEntity {

	/**
	 * A provided ballot id which will identify the ballot.
	 */
	@Id
	@JsonProperty("id")
	private String ballotId;

	/**
	 * The identifier of an election event for the current ballot.
	 */
	@JsonIgnore
	private String electionEventId;

	/**
	 * The ballot in json format.
	 */
	private byte[] ballotJson;

	/**
	 * The ballotTexts in json format.
	 */
	private byte[] ballotTextsJson;

	@Version
	private Integer changeControlId;

	public BallotDataEntity() {
	}

	private BallotDataEntity(final String ballotId, final String electionEventId, final byte[] ballotJson, final byte[] ballotTextsJson) {
		this.ballotId = ballotId;
		this.electionEventId = electionEventId;
		this.ballotJson = ballotJson;
		this.ballotTextsJson = ballotTextsJson;
	}

	public String getBallotId() {
		return ballotId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public byte[] getBallotJson() {
		return ballotJson;
	}

	public byte[] getBallotTextsJson() {
		return ballotTextsJson;
	}

	public Integer getChangeControlId() {
		return changeControlId;
	}

	public static class Builder {
		private String ballotId;
		private String electionEventId;
		private byte[] ballotJson;
		private byte[] ballotTextsJson;

		public Builder setBallotId(final String ballotId) {
			this.ballotId = ballotId;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setBallotJson(final byte[] ballotJson) {
			this.ballotJson = ballotJson;
			return this;
		}

		public Builder setBallotTextsJson(final byte[] ballotTextsJson) {
			this.ballotTextsJson = ballotTextsJson;
			return this;
		}

		public BallotDataEntity build() {
			return new BallotDataEntity(ballotId, electionEventId, ballotJson, ballotTextsJson);
		}
	}
}
