/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;

/**
 * The Class ElectionEventListResource.
 */
public class ElectionEventListResourceWithPagination {

	/**
	 * The election event resources.
	 */
	private final List<ElectionEventResource> electionEventResources = new ArrayList<ElectionEventResource>();
	/**
	 * The resource type.
	 */
	private String resourceType;
	/**
	 * The pagination.
	 */
	private ListPagination pagination = new ListPagination();

	/**
	 * The sort way.
	 */
	private ListSorting sort = new ListSorting();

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
	 * Gets the election event resources.
	 *
	 * @return Returns the electionEventResources.
	 */
	public List<ElectionEventResource> getEntities() {
		return electionEventResources;
	}

	/**
	 * Gets the pagination.
	 *
	 * @return Returns the pagination.
	 */
	public ListPagination getPagination() {
		return pagination;
	}

	/**
	 * Sets the pagination.
	 *
	 * @param pagination The pagination to set.
	 */
	public void setPagination(final ListPagination pagination) {
		this.pagination = pagination;
	}

	/**
	 * Gets the sort.
	 *
	 * @return Returns the sort.
	 */
	public ListSorting getSort() {
		return sort;
	}

	/**
	 * Sets the sort.
	 *
	 * @param sort The sort to set.
	 */
	public void setSort(final ListSorting sort) {
		this.sort = sort;
	}
}
