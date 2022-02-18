/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResourceWithPagination;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserResource;
import ch.post.it.evoting.configuration.core.usermanagement.service.UserManagementService;
import ch.post.it.evoting.configuration.core.usermanagement.service.beans.UserResourceResponse;
import ch.post.it.evoting.configuration.model.entity.Role;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.configuration.model.repository.UserRepository;

public class UserManagementServiceImplTest {

	@InjectMocks
	private final UserManagementService classUnderTest = new UserManagementServiceImpl();
	@Spy
	private final PaginationInfoValidator paginationInfoValidator = new PaginationInfoValidator();
	@Spy
	private final PKBDFProxy pkbdfProxy = new PKBDFProxy();
	@Mock
	private UserRepository userRepository;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void testSearchUsersSuccessful() {

		/* Preparation */
		final PaginationInfo paginationInfo = new PaginationInfo("0", "10");
		final List<User> userList = new ArrayList<>();

		for (int i = 0; i < 10; i++) {
			final User user = new User();
			user.setUsername("username" + i);
			user.setEnabled(true);
			user.setModified(new Date());
			user.setCreated(new Date());

			userList.add(user);
		}

		Mockito.when(userRepository.findAll(0, 10, null, null)).thenReturn(userList);
		Mockito.when(userRepository.count()).thenReturn(20l);

		/* Execution */
		final UserListResourceWithPagination userListResult = classUnderTest.listUsers(paginationInfo);

		/* Verification */
		assertEquals(20, userListResult.getPagination().getCount());
		assertEquals(10, userListResult.getEntities().size());
		assertEquals("username0", userListResult.getEntities().get(0).getUsername());
	}

	@Test
	public void testCreateUserSuccessful() {
		/* Preparation */
		final UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		Mockito.when(userRepository.findByUsernameIgnoreCase("username")).thenReturn(null);
		Mockito.when(userRepository.findRoleByName("role")).thenReturn(new Role());

		/* Execution */
		final UserResourceResponse response = classUnderTest.createUser(userResource);

		/* Verification */
		assertNotNull(response.getId());
	}

	@Test
	public void testCreateUserErrorDuplicate() {
		/* Preparation */
		final UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		Mockito.when(userRepository.findByUsernameIgnoreCase("username")).thenReturn(new User());

		/* Execution */
		final UserResourceResponse response = classUnderTest.createUser(userResource);

		/* Verification */
		assertNull(response.getId());
		assertEquals(1, response.getErrors().size());
		assertEquals("username.exists", response.getErrors().get(0).getCode());
	}

	@Test
	public void testCreateUserErrorRoleNotFound() {
		/* Preparation */
		final UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		Mockito.when(userRepository.findByUsernameIgnoreCase("username")).thenReturn(null);
		Mockito.when(userRepository.findRoleByName("role")).thenReturn(null);

		/* Execution */
		final UserResourceResponse response = classUnderTest.createUser(userResource);

		/* Verification */
		assertNull(response.getId());
		assertEquals(1, response.getErrors().size());
		assertEquals("role.notfound", response.getErrors().get(0).getCode());
	}

	@Test
	public void testUpdateUserSuccessful() {
		/* Preparation */
		final String fieldName = "id";
		final String fieldValue = "aabbcc";

		final User existingUser = new User();
		existingUser.setUsername("username");
		existingUser.setSalt("5h7WODAL7rjRvlKcWWbijiXqnmT7oO6WVIf1BDjLncU=");

		final UserResource userResource = new UserResource();
		userResource.setUsername("username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		Mockito.when(userRepository.find(fieldName, fieldValue)).thenReturn(Arrays.asList(existingUser));
		Mockito.when(userRepository.findByUsernameIgnoreCase("username")).thenReturn(null);
		Mockito.when(userRepository.findRoleByName("role")).thenReturn(new Role());

		/* Execution */
		final UserResourceResponse response = classUnderTest.updateUser(userResource, fieldName, fieldValue);

		/* Verification */
		assertEquals(0, response.getErrors().size());
	}

	@Test
	public void testUpdateUserErrorDuplicate() {
		/* Preparation */
		final String fieldName = "id";
		final String fieldValue = "aabbcc";

		final User existingUser = new User();
		existingUser.setUsername("username");
		existingUser.setSalt("5h7WODAL7rjRvlKcWWbijiXqnmT7oO6WVIf1BDjLncU=");

		final User duplicateUser = new User();
		duplicateUser.setId("xxyyzz");
		duplicateUser.setUsername("duplicate-username");

		final UserResource userResource = new UserResource();
		userResource.setUsername("duplicate-username");
		userResource.setFirstName("firstName");
		userResource.setLastName("lastName");
		userResource.setPassword("password");
		userResource.setPhoneNumber("phoneNumber");
		userResource.setRole("role");

		Mockito.when(userRepository.find(fieldName, fieldValue)).thenReturn(Arrays.asList(existingUser));
		Mockito.when(userRepository.findByUsernameIgnoreCase("duplicate-username")).thenReturn(duplicateUser);
		Mockito.when(userRepository.findRoleByName("role")).thenReturn(new Role());

		/* Execution */
		final UserResourceResponse response = classUnderTest.updateUser(userResource, fieldName, fieldValue);

		/* Verification */
		assertEquals(1, response.getErrors().size());
		assertEquals("username.exists", response.getErrors().get(0).getCode());
	}

	@Test
	public void testRemoveUserSuccessful() {

		/* Preparation */
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(new ArrayList<String>());
		entitiesToRemove.getIdsToRemove().add("aabbcc");
		entitiesToRemove.getIdsToRemove().add("xxyyzz");

		/* Execution */
		final RemoveEntitiesResponse response = classUnderTest.removeUsers(entitiesToRemove);

		/* Verification */
		assertEquals(0, response.getErrors().size());
		assertEquals(2, response.getTotalEntities());
	}

}

