/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResource;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResourceWithPagination;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserResource;
import ch.post.it.evoting.configuration.core.usermanagement.service.UserManagementService;
import ch.post.it.evoting.configuration.core.usermanagement.service.beans.UserResourceResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Controller
@Api(value = "/user_management")
public class UserManagementController {

	@Autowired
	private UserManagementService userManagementService;

	/**
	 * Gets the user list
	 *
	 * @param offset
	 * @param orderDirections
	 * @param orderFieldNames
	 * @param size            per page
	 * @return user list
	 */
	@ApiOperation(value = "Get all users with pagination", response = UserListResourceWithPagination.class)
	@RequestMapping(value = "/api/user_management", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN')")
	public ResponseEntity<UserListResourceWithPagination> getUserList(
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "orderDirection", required = false)
			final String orderDirections,
			@RequestParam(value = "orderFieldName", required = false)
			final String orderFieldNames,
			@RequestParam(value = "size", required = false)
			final String size) {

		final UserListResourceWithPagination userListResource = userManagementService
				.listUsers(new PaginationInfo(offset, size, orderFieldNames, orderDirections));

		HttpStatus httpStatus = HttpStatus.OK;

		final List<ResponseError> errors = userListResource.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + " Getting the user list.");

		return new ResponseEntity<UserListResourceWithPagination>(userListResource, httpStatus);
	}

	/**
	 * Get all users by field name and value
	 *
	 * @param fieldName
	 * @param fieldValue
	 * @return user list
	 */
	@ApiOperation(value = "Get all users by field name and value", response = UserListResourceWithPagination.class)
	@RequestMapping(value = "/api/user_management/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN')")
	public ResponseEntity<UserListResource> getUserList(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue) {

		final UserListResource userListResource = userManagementService.getUsers(fieldName, fieldValue);

		HttpStatus httpStatus = HttpStatus.OK;

		final List<ResponseError> errors = userListResource.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + " Getting the user.");

		return new ResponseEntity<UserListResource>(userListResource, httpStatus);

	}

	/**
	 * Creates new user from client data
	 *
	 * @param userResource
	 * @return user creation response
	 */
	@ApiOperation(value = "Creates new user from body data", response = UserListResourceWithPagination.class)
	@RequestMapping(value = "/api/user_management", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN')")
	public ResponseEntity<UserResourceResponse> createUser(
			@RequestBody
			final
			UserResource userResource) {
		final UserResourceResponse userResourceResponse = userManagementService.createUser(userResource);

		HttpStatus httpStatus = HttpStatus.OK;

		final List<ResponseError> errors = userResourceResponse.getErrors();

		if (errors != null && !errors.isEmpty()) {
			userResourceResponse.setMessage("Error creating user");
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + " Creating user.");

		return new ResponseEntity<UserResourceResponse>(userResourceResponse, httpStatus);
	}

	/**
	 * Update user from client data
	 *
	 * @param userResource
	 * @return user creation response
	 */
	@ApiOperation(value = "Update user from client data", response = UserListResourceWithPagination.class)
	@RequestMapping(value = "/api/user_management/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN')")
	public ResponseEntity<UserResourceResponse> updateUser(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@RequestBody
			final
			UserResource userResource) {
		final UserResourceResponse userResourceResponse = userManagementService.updateUser(userResource, fieldName, fieldValue);

		HttpStatus httpStatus = HttpStatus.OK;

		final List<ResponseError> errors = userResourceResponse.getErrors();

		if (errors != null && !errors.isEmpty()) {
			userResourceResponse.setMessage("Error updating user");
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + " Updating user.");

		return new ResponseEntity<UserResourceResponse>(userResourceResponse, httpStatus);
	}

	/**
	 * Removes the users
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove users by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/api/user_management", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN')")
	public ResponseEntity<RemoveEntitiesResponse> removeUsers(
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse response = userManagementService.removeUsers(entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (response.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + " Removing user(s).");

		return new ResponseEntity<RemoveEntitiesResponse>(response, httpStatus);
	}

}
