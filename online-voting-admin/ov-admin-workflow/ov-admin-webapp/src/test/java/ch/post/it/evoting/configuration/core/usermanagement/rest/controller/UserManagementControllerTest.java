/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.rest.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResourceWithPagination;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserResource;
import ch.post.it.evoting.configuration.core.usermanagement.service.UserManagementService;
import ch.post.it.evoting.configuration.core.usermanagement.service.beans.UserResourceResponse;

public class UserManagementControllerTest {

	@InjectMocks
	private final UserManagementController classUnderTest = new UserManagementController();

	@Mock
	private UserManagementService userManagementService;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void getUserListSuccessful() {

		/* Preparation */
		UserListResourceWithPagination userListResource = new UserListResourceWithPagination();
		userListResource.getEntities().add(new UserResource());
		Mockito.when(userManagementService.listUsers(Mockito.any())).thenReturn(userListResource);

		/* Execution */
		ResponseEntity<UserListResourceWithPagination> result = classUnderTest.getUserList("0", null, null, "10");

		/* Verification */
		assertEquals(1, result.getBody().getEntities().size());
	}

	@Test
	public void getUserListError() {

		/* Preparation */
		UserListResourceWithPagination userListResource = new UserListResourceWithPagination();
		ResponseError err = new ResponseError();
		err.setCode("test");
		userListResource.getErrors().add(err);
		Mockito.when(userManagementService.listUsers(Mockito.any())).thenReturn(userListResource);

		/* Execution */
		ResponseEntity<UserListResourceWithPagination> result = classUnderTest.getUserList("0", null, null, "10");

		/* Verification */
		assertEquals(0, result.getBody().getEntities().size());
		assertEquals(1, result.getBody().getErrors().size());
	}

	@Test
	public void createUserError() {
		/* Preparation */
		UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		UserResourceResponse userResourceResponse = new UserResourceResponse();
		ResponseError err = new ResponseError();
		err.setCode("test");
		userResourceResponse.getErrors().add(err);

		Mockito.when(userManagementService.createUser(userResource)).thenReturn(userResourceResponse);

		/* Execution */
		ResponseEntity<UserResourceResponse> result = classUnderTest.createUser(userResource);

		/* Verification */
		assertEquals(1, result.getBody().getErrors().size());
	}

	@Test
	public void createUserSuccessful() {
		/* Preparation */
		final String userId = "aabbcc";

		UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		UserResourceResponse userResourceResponse = new UserResourceResponse();
		userResourceResponse.setId(userId);

		Mockito.when(userManagementService.createUser(userResource)).thenReturn(userResourceResponse);

		/* Execution */
		ResponseEntity<UserResourceResponse> result = classUnderTest.createUser(userResource);

		/* Verification */
		assertEquals("aabbcc", result.getBody().getId());
	}

	@Test
	public void updateUserSuccessful() {
		/* Preparation */
		final String idKey = "id";
		final String userId = "aabbcc";

		UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		UserResourceResponse userResourceResponse = new UserResourceResponse();
		Mockito.when(userManagementService.updateUser(userResource, idKey, userId)).thenReturn(userResourceResponse);

		/* Execution */
		ResponseEntity<UserResourceResponse> result = classUnderTest.updateUser(idKey, userId, userResource);

		/* Verification */
		assertEquals(0, result.getBody().getErrors().size());
	}

}
