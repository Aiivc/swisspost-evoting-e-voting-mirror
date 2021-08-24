/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.account;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class UserDetailsServiceImplTest.
 */
public class UserDetailsServiceImplTest {

	/**
	 * The mock service.
	 */
	@Mock
	private UserService mockService;

	/**
	 * The mock user.
	 */
	@Mock
	private User mockUser;

	/**
	 * The user details service impl.
	 */
	@InjectMocks
	private UserDetailsServiceImpl userDetailsServiceImpl;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test method for
	 * {@link UserDetailsServiceImpl#loadUserByUsername(java.lang.String)}
	 * .
	 */
	@Test
	public void testLoadUserByUsername() {
		String username = "myname";

		when(mockService.findByUsername(username)).thenReturn(mockUser);

		userDetailsServiceImpl.loadUserByUsername(username);

		verify(mockService).findByUsername(username);
	}

	/**
	 * Test load user by invalid username.
	 */
	@Test
	public void testLoadUserByInvalidUsername() {
		String username = "myname";

		try {
			userDetailsServiceImpl.loadUserByUsername(username);
			fail("Expected a UsernameNotFoundException to be thrown");
		} catch (UsernameNotFoundException e) {
			assertEquals("UsernameNotFoundException", e.getMessage(), "No user found with username: " + username);
		}
	}

}
