/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class ElectionEventOverview.
 */
public class ElectionEventOverview {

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
	 * The title.
	 */
	@JsonProperty("title")
	private String title;
	/**
	 * The counters.
	 */
	@JsonProperty("counters")
	private BusinessObjectCounters counters;
	/**
	 * The message.
	 */
	@JsonProperty("message")
	private String message;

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
	 * Gets the title.
	 *
	 * @return the title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title the title to set
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the counters.
	 *
	 * @return the counters
	 */
	public BusinessObjectCounters getCounters() {
		return counters;
	}

	/**
	 * Sets the counters.
	 *
	 * @param counters the counters to set
	 */
	public void setCounters(final BusinessObjectCounters counters) {
		this.counters = counters;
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

	/**
	 * Gets the errors.
	 *
	 * @return the errors
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}
}
