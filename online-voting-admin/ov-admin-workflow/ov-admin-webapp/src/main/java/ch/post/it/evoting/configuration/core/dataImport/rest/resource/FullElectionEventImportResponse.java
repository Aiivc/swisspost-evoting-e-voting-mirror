/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class FullElectionEventImportResponse.
 */
@JsonInclude(Include.NON_NULL)
public class FullElectionEventImportResponse implements Serializable {

	/**
	 * serialVersionUID
	 */
	private static final long serialVersionUID = -2321760916104606181L;
	/**
	 * The election event id.
	 */
	@JsonProperty("electionEventIdsCreated")
	private final List<String> electionEventIdsCreated = new ArrayList<String>();
	/**
	 * The id.
	 */
	@JsonProperty("id")
	private String id;
	/**
	 * The errors.
	 */
	@JsonProperty("errors")
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * The record create set.
	 */
	@JsonIgnore
	private boolean recordCreateSet = true;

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

	/**
	 * Gets the election event ids created.
	 *
	 * @return Returns the electionEventIdsCreated.
	 */
	public List<String> getElectionEventIdsCreated() {
		return electionEventIdsCreated;
	}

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
	 * Checks if is record create set.
	 *
	 * @return Returns the recordCreateSet.
	 */
	public boolean isRecordCreateSet() {
		return recordCreateSet;
	}

	/**
	 * Sets the record create set.
	 *
	 * @param recordCreateSet The recordCreateSet to set.
	 */
	public void setRecordCreateSet(final boolean recordCreateSet) {
		this.recordCreateSet = recordCreateSet;
	}
}
