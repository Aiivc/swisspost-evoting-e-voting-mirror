/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class AdministrationAuthorityAuthorization.
 */
public class AdministrationAuthorityAuthorization implements EntityAuthorization {

	/**
	 * The administration authority permissions.
	 */
	private List<String> administrationAuthorityPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return administrationAuthorityPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("administrationAuthority")
	public void setEntityPermissions(final List<String> entityPermissions) {
		administrationAuthorityPermissions = entityPermissions;
	}

}
