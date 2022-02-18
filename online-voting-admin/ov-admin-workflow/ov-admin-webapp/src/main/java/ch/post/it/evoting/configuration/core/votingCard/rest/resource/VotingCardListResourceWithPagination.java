/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;

/**
 * The Class VotingCardListResourceWithPagination.
 */
public class VotingCardListResourceWithPagination {

	/**
	 * The voting card resources.
	 */
	private final List<VotingCardResource> votingCardResources = new ArrayList<VotingCardResource>();
	/**
	 * The resource type.
	 */
	private String resourceType;
	/**
	 * The pagination.
	 */
	private ListPagination pagination = new ListPagination();

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the entities.
	 *
	 * @return Returns the votingCardResources.
	 */
	public List<VotingCardResource> getEntities() {
		return votingCardResources;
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
}
