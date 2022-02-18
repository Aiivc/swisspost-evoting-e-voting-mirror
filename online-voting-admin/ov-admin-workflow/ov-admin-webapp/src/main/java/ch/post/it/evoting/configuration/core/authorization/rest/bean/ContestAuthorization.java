/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class ContestAuthorization.
 */
public class ContestAuthorization implements EntityAuthorization {

	/**
	 * The contest permissions.
	 */
	private List<String> contestPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return contestPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("contest")
	public void setEntityPermissions(final List<String> entityPermissions) {
		contestPermissions = entityPermissions;
	}
}
