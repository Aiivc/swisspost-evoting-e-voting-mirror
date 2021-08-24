/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class ContestListResource.
 */
@JsonInclude(Include.NON_NULL)
@JsonPropertyOrder({ "resourceType", "electionEventTitle", "entities", "translations", "errors" })
public class ContestListRESTResource {

	/**
	 * The contest resource.
	 */
	private final List<ContestRESTResource> contestResource = new ArrayList<>();
	/**
	 * The resource type.
	 */
	private String resourceType;
	/**
	 * The election event title.
	 */
	private String electionEventTitle;
	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<>();

	/**
	 * Gets the entities.
	 *
	 * @return the entities
	 */
	public List<ContestRESTResource> getEntities() {
		return contestResource;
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

	/**
	 * Gets the resource type.
	 *
	 * @return Returns the resourceType.
	 */
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * Sets the resource type.
	 *
	 * @param resourceType The resourceType to set.
	 */
	public void setResourceType(final String resourceType) {
		this.resourceType = resourceType;
	}

	/**
	 * Gets the election event title.
	 *
	 * @return Returns the electionEventTitle.
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Sets the election event title.
	 *
	 * @param electionEventTitle The electionEventTitle to set.
	 */
	public void setElectionEventTitle(final String electionEventTitle) {
		this.electionEventTitle = electionEventTitle;
	}
}
