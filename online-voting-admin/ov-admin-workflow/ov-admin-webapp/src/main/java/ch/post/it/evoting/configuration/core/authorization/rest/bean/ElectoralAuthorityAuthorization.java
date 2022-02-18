/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class ElectoralAuthorityAuthorization.
 */
public class ElectoralAuthorityAuthorization implements EntityAuthorization {

	/**
	 * The electoral authority permissions.
	 */
	private List<String> electoralAuthorityPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return electoralAuthorityPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("electoralAuthority")
	public void setEntityPermissions(final List<String> entityPermissions) {
		electoralAuthorityPermissions = entityPermissions;
	}
}
