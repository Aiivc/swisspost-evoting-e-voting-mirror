/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.service.beans;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class UserResourceResponse.
 */
@JsonInclude(Include.NON_NULL)
public class UserResourceResponse {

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
	 * The message.
	 */
	@JsonProperty("message")
	private String message;
	/**
	 * Creation date time
	 **/
	@JsonProperty("created")
	private String created;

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

	public String getCreated() {
		return created;
	}

	public void setCreated(final String created) {
		this.created = created;
	}

}
