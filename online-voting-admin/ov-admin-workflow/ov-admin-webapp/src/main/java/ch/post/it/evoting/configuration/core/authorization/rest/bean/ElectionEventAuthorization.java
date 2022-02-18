/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class ElectionEventAuthorization.
 */
public class ElectionEventAuthorization implements EntityAuthorization {

	/**
	 * The election event permissions.
	 */
	private List<String> electionEventPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return electionEventPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("electionEvent")
	public void setEntityPermissions(final List<String> entityPermissions) {
		electionEventPermissions = entityPermissions;
	}
}
