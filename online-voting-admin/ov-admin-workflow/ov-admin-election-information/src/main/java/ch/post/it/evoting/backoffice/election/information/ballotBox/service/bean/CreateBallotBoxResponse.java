/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class CreateBallotBoxResponse.
 */
@JsonInclude(Include.NON_NULL)
public class CreateBallotBoxResponse {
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
	 * The ballot id.
	 */
	@JsonProperty("ballotId")
	private String ballotId;

	/**
	 * The electoral authority id.
	 */
	@JsonProperty("electoralAuthorityId")
	private String electoralAuthorityId;

	/**
	 * The message.
	 */
	@JsonProperty("message")
	private String message;

	/**
	 * The errors.
	 */
	@JsonProperty("errors")
	private List<ResponseError> errors = new ArrayList<ResponseError>();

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
	 * Gets the ballot id.
	 *
	 * @return the ballotId
	 */
	public String getBallotId() {
		return ballotId;
	}

	/**
	 * Sets the ballot id.
	 *
	 * @param ballotId the ballotId to set
	 */
	public void setBallotId(final String ballotId) {
		this.ballotId = ballotId;
	}

	/**
	 * Gets the electoral authority id.
	 *
	 * @return the electoralAuthorityId
	 */
	public String getElectoralAuthorityId() {
		return electoralAuthorityId;
	}

	/**
	 * Sets the electoral authority id.
	 *
	 * @param electoralAuthorityId the electoralAuthorityId to set
	 */
	public void setElectoralAuthorityId(final String electoralAuthorityId) {
		this.electoralAuthorityId = electoralAuthorityId;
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

	/**
	 * Sets the errors.
	 *
	 * @param errors The errors to set.
	 */
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}
}
