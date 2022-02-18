/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class CreateElectionEventResponse.
 */
@JsonInclude(Include.NON_NULL)
public class CreateElectionEventResponse {

	/**
	 * The id.
	 */
	@JsonProperty("id")
	private String id;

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
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id the id to set
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the message.
	 *
	 * @return the message
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Sets the message.
	 *
	 * @param message the message to set
	 */
	public void setMessage(final String message) {
		this.message = message;
	}

	public List<ResponseError> getErrors() {
		return errors;
	}

	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

}
