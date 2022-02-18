/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.resource;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class VotingCardStatus.
 */
@JsonInclude(Include.NON_NULL)
public class VotingCardStatus {

	/**
	 * The voting card id.
	 */
	private String votingCardId;

	/**
	 * The state.
	 */
	private String status;

	/**
	 * Gets the voting card id.
	 *
	 * @return Returns the votingCardId.
	 */
	public String getVotingCardId() {
		return votingCardId;
	}

	/**
	 * Sets the voting card id.
	 *
	 * @param votingCardId The votingCardId to set.
	 */
	public void setVotingCardId(final String votingCardId) {
		this.votingCardId = votingCardId;
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final String status) {
		this.status = status;
	}
}
