/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.resource;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;

/**
 * The Class VotingCardSetListResourceWithPagination.
 */
@JsonInclude(Include.NON_NULL)
public class VotingCardSetListResourceWithPagination {

	/**
	 * The voting card set resources.
	 */
	private final List<VotingCardSetResource> votingCardSetResources = new ArrayList<VotingCardSetResource>();
	/**
	 * The pagination.
	 */
	private final ListPagination pagination = new ListPagination();
	/**
	 * The sort.
	 */
	private final ListSorting sort = new ListSorting();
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
	 * Gets the election event title.
	 *
	 * @return the electionEventTitle
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Sets the election event title.
	 *
	 * @param electionEventTitle the electionEventTitle to set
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
	 * Gets the pagination.
	 *
	 * @return the pagination
	 */
	public ListPagination getPagination() {
		return pagination;
	}

	/**
	 * Gets the sort.
	 *
	 * @return the sort
	 */
	public ListSorting getSort() {
		return sort;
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
	 * @param errors the new errors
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
}
