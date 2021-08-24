/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;

/**
 * The Class ContestListResourceWithPagination.
 */
@JsonInclude(Include.NON_NULL)
public class ContestListRESTResourceWithPagination {

	/**
	 * The contest resources.
	 */
	private final List<ContestRESTResource> contestResources = new ArrayList<ContestRESTResource>();
	/**
	 * The resource type.
	 */
	private String resourceType;
	/**
	 * The election event title.
	 */
	private String electionEventTitle;
	/**
	 * The pagination.
	 */
	private ListPagination pagination = new ListPagination();

	/**
	 * The sort.
	 */
	private ListSorting sort = new ListSorting();

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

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

	/**
	 * Gets the entities.
	 *
	 * @return the entities
	 */
	public List<ContestRESTResource> getEntities() {
		return contestResources;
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
	 * Sets the pagination.
	 *
	 * @param pagination the new pagination
	 */
	public void setPagination(final ListPagination pagination) {
		this.pagination = pagination;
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
	 * Sets the sort.
	 *
	 * @param sort the new sort
	 */
	public void setSort(final ListSorting sort) {
		this.sort = sort;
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
}
