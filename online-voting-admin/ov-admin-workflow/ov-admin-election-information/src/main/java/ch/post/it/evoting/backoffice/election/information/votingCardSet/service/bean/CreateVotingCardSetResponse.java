/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class CreateVotingCardSetResponse.
 */
@JsonInclude(Include.NON_NULL)
public class CreateVotingCardSetResponse {
	/**
	 * The errors.
	 */
	@JsonProperty("errors")
	private final List<ResponseError> errors = new ArrayList<ResponseError>();
	/**
	 * The id.
	 */
	@JsonProperty("id")
	private String id;
	/**
	 * The election event id.
	 */
	@JsonProperty("electionEventId")
	private String electionEventId;
	/**
	 * The ballot box id.
	 */
	@JsonProperty("ballotBoxId")
	private String ballotBoxId;
	/**
	 * The message.
	 */
	@JsonProperty("message")
	private String message;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return Returns the electionEventId.
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Sets the election event id.
	 *
	 * @param electionEventId The electionEventId to set.
	 */
	public void setElectionEventId(final String electionEventId) {
		this.electionEventId = electionEventId;
	}

	/**
	 * Gets the ballot box id.
	 *
	 * @return the ballotBoxId
	 */
	public String getBallotBoxId() {
		return ballotBoxId;
	}

	/**
	 * Sets the ballot box id.
	 *
	 * @param ballotBoxId the ballotBoxId to set
	 */
	public void setBallotBoxId(final String ballotBoxId) {
		this.ballotBoxId = ballotBoxId;
	}

	/**
	 * Gets the message.
	 *
	 * @return Returns the message.
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Sets the message.
	 *
	 * @param message The message to set.
	 */
	public void setMessage(final String message) {
		this.message = message;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}
}
