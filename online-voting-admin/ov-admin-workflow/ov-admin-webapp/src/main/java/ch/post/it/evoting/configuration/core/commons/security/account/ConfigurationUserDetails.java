/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.account;

import java.util.ArrayList;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class ConfigurationUserDetails.
 */
public class ConfigurationUserDetails implements UserDetails {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 4259489680582152263L;

	/**
	 * The _user.
	 */
	private final User user;

	/**
	 * Instantiates a new configuration user details.
	 *
	 * @param user the user
	 */
	public ConfigurationUserDetails(final User user) {
		this.user = user;
	}

	/**
	 * This method get the system user roles and converts them to Spring Security Authorities.
	 *
	 * @return the authorities
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

		LogUtil.info("Building Authorities...");

		final ArrayList<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>();

		if (user.getRole() != null) {
			authorities.add(new RoleGrantedAuthority(user.getRole(), user.isPasswordActivated()));
		}

		LogUtil.info("Building Authorities Done.");

		return authorities;
	}

	/**
	 * Gets the User Password.
	 *
	 * @return the password
	 */
	@Override
	public String getPassword() {
		return user.getPassword();
	}

	/**
	 * Gets the User Name.
	 *
	 * @return the username
	 */
	@Override
	public String getUsername() {
		return user.getUsername();
	}

	/**
	 * Check if the user is enabled.
	 *
	 * @return true, if is enabled
	 */
	@Override
	public boolean isEnabled() {
		return user.isEnabled();
	}

	/**
	 * Check if the user is enabled.
	 *
	 * @return true, if is account non expired
	 */
	@Override
	public boolean isAccountNonExpired() {
		return isEnabled();
	}

	/**
	 * Check if the user is enabled.
	 *
	 * @return true, if is account non locked
	 */
	@Override
	public boolean isAccountNonLocked() {
		return isEnabled();
	}

	/**
	 * Check if the user is enabled.
	 *
	 * @return true, if is credentials non expired
	 */
	@Override
	public boolean isCredentialsNonExpired() {
		return isEnabled();
	}

	/**
	 * Gets the first name.
	 *
	 * @return the first name
	 */
	public String getFirstName() {
		return user.getFirstName();
	}

	/**
	 * Gets the last name.
	 *
	 * @return the last name
	 */
	public String getLastName() {
		return user.getLastName();
	}

	/**
	 * Gets the email.
	 *
	 * @return the email
	 */
	public String getEmail() {
		return user.getEmail();
	}
}
