/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResource;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResourceWithPagination;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserResource;
import ch.post.it.evoting.configuration.core.usermanagement.service.beans.UserResourceResponse;

public interface UserManagementService {

	/**
	 * List existing users
	 *
	 * @param paginationInfo
	 * @return the user list with pagination
	 */
	UserListResourceWithPagination listUsers(final PaginationInfo paginationInfo);

	/**
	 * Creates new user from userResource
	 *
	 * @param userResource with user data from the client
	 * @return response containing the new user id if successful or the error list otherwise
	 */
	UserResourceResponse createUser(UserResource userResource);

	/**
	 * Get users by key value
	 *
	 * @param fieldName  key
	 * @param fieldValue value
	 * @return the user list
	 */
	UserListResource getUsers(String fieldName, String fieldValue);

	/**
	 * Updates user based on key value
	 *
	 * @param userResource user client data
	 * @param fieldName    key
	 * @param fieldValue   value
	 * @return the update response
	 */
	UserResourceResponse updateUser(UserResource userResource, String fieldName, String fieldValue);

	/**
	 * Removes users
	 *
	 * @param entitiesToRemove
	 * @return the remove response
	 */
	RemoveEntitiesResponse removeUsers(EntitiesToRemove entitiesToRemove);

}


