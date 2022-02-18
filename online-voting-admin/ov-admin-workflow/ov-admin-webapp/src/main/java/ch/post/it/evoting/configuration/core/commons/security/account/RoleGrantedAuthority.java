/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.account;

import org.springframework.security.core.GrantedAuthority;

import ch.post.it.evoting.configuration.model.entity.Role;

public class RoleGrantedAuthority implements GrantedAuthority {
	private static final long serialVersionUID = -6303883051930499746L;

	private static final String ROLE_PRE_ACTIVATION = "PREACTIVE";

	private final boolean passwordActivated;
	private final Role role;

	public RoleGrantedAuthority(final Role role, final boolean passwordActivated) {
		this.role = role;
		this.passwordActivated = passwordActivated;
	}

	@Override
	public String getAuthority() {
		if (passwordActivated) {
			return role.getName();
		} else {
			return ROLE_PRE_ACTIVATION;
		}
	}
}
