/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.account;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import org.springframework.security.core.GrantedAuthority;

import ch.post.it.evoting.configuration.model.entity.Role;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class ConfigurationUserDetailsTest.
 */
public class ConfigurationUserDetailsTest {

	/**
	 * The _configuration user details.
	 */
	private ConfigurationUserDetails configurationUserDetails;

	/**
	 * Setup the test.
	 */
	@Before
	public void setup() {
		configurationUserDetails = new ConfigurationUserDetails(buildUser());
	}

	/**
	 * Test method for {@link ConfigurationUserDetails#getAuthorities()} .
	 */
	@Test
	public void testGetAuthorities() {

		@SuppressWarnings("unchecked")
		final ArrayList<GrantedAuthority> authorities = (ArrayList<GrantedAuthority>) configurationUserDetails.getAuthorities();

		assertNotNull(authorities);
		assertEquals(1, authorities.size());
		assertEquals("ADMIN", authorities.get(0).getAuthority());
		assertEquals("pwd", configurationUserDetails.getPassword());
		assertEquals("extus", configurationUserDetails.getUsername());
		assertEquals(true, configurationUserDetails.isAccountNonExpired());
		assertEquals(true, configurationUserDetails.isCredentialsNonExpired());
		assertEquals(true, configurationUserDetails.isAccountNonLocked());
		assertEquals(true, configurationUserDetails.isEnabled());
	}

	/**
	 * Builds the user.
	 *
	 * @return the user
	 */
	private User buildUser() {
		final User newUser = new User();
		newUser.setId("U1");
		newUser.setPassword("pwd");
		newUser.setUsername("extus");
		newUser.setEnabled(true);
		newUser.setPasswordActivated(true);

		final Role newRole = new Role();
		newRole.setId("R1");
		newRole.setName("ADMIN");

		newUser.setRole(newRole);

		return newUser;
	}
}
