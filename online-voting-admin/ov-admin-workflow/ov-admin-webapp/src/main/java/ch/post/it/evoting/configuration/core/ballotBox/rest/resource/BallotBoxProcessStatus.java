/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.resource;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class VotingCardStatus.
 */
@JsonInclude(Include.NON_NULL)
public class BallotBoxProcessStatus {

	/**
	 * The voting card id.
	 */
	private String ballotBoxId;

	/**
	 * The state.
	 */
	private String processStatus;

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public void setBallotBoxId(String ballotBoxId) {
		this.ballotBoxId = ballotBoxId;
	}

	public String getProcessStatus() {
		return processStatus;
	}

	public void setProcessStatus(String processStatus) {
		this.processStatus = processStatus;
	}

}
