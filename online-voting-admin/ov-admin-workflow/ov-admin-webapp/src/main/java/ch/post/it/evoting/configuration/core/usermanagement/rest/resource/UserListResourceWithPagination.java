/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.rest.resource;

import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;

public class UserListResourceWithPagination extends UserListResource {

	private ListPagination pagination = new ListPagination();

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
