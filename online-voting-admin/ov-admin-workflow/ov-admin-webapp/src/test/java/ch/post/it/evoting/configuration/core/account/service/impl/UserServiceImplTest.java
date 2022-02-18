/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.account.service.impl;

import static org.junit.Assert.assertNotNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.configuration.model.repository.UserRepository;

/**
 * The Class UserServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

	/**
	 * The _user service.
	 */
	@InjectMocks
	private final UserService _userService = new UserServiceImpl();

	/**
	 * The _mocked user repository.
	 */
	@Mock
	private UserRepository _mockedUserRepository;

	/**
	 * The _mocked user.
	 */
	@Mock
	private User _mockedUser;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		_mockedUser.setFirstName("admin");
	}

	/**
	 * Test find by username normal.
	 */
	@Test
	public void testFindByUsernameNormal() {

		Mockito.when(_mockedUserRepository.findByUsernameIgnoreCase("admin")).thenReturn(_mockedUser);

		final User user = _userService.findByUsername("admin");
		assertNotNull(user);

		Mockito.verify(_mockedUserRepository, Mockito.times(1)).findByUsernameIgnoreCase("admin");

	}
}
