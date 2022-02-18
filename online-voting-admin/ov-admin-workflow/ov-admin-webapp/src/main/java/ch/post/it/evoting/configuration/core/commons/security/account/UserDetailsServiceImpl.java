/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.account;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.CannotCreateTransactionException;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class UserDetailsServiceImpl.
 */
@Component
public class UserDetailsServiceImpl implements UserDetailsService {

	/**
	 * The _service.
	 */
	@Autowired
	private UserService service;

	/**
	 * Uses a service to load the user from the model.
	 *
	 * @param username is the username of the user
	 * @return the user details
	 * @throws UsernameNotFoundException the username not found exception
	 */
	@Override
	public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {

		User user = null;
		try {
			user = service.findByUsername(username);

			if (user == null) {
				LogUtil.error("No user found with username: " + username);
				throw new UsernameNotFoundException("No user found with username: " + username);
			}

			LogUtil.info("User found: " + username);
		} catch (final CannotCreateTransactionException e) {
			LogUtil.error(e, "Error connecting to DB");
			throw new UsernameNotFoundException("No user found with username: " + username);
		}

		return new ConfigurationUserDetails(user);
	}
}
