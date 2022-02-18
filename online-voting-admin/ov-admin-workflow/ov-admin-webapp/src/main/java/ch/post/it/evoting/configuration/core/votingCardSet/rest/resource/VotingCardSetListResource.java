/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.resource;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class VotingCardSetListResource.
 */
@JsonInclude(Include.NON_NULL)
public class VotingCardSetListResource {

	/**
	 * The voting card set resources.
	 */
	private final List<VotingCardSetResource> votingCardSetResources = new ArrayList<VotingCardSetResource>();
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
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the resource type.
	 *
	 * @return the resource type
	 */
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * Sets the resource type.
	 *
	 * @param resourceType the new resource type
	 */
	public void setResourceType(final String resourceType) {
		this.resourceType = resourceType;
	}

	/**
	 * Gets the election event title.
	 *
	 * @return the election event title
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Sets the election event title.
	 *
	 * @param electionEventTitle the new election event title
	 */
	public void setElectionEventTitle(final String electionEventTitle) {
		this.electionEventTitle = electionEventTitle;
	}

	/**
	 * Gets the entities.
	 *
	 * @return the entities
	 */
	public List<VotingCardSetResource> getEntities() {
		return votingCardSetResources;
	}

	/**
	 * Gets the errors.
	 *
	 * @return the errors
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
