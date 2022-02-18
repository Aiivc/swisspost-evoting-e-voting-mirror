/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class BallotAuthorization.
 */
public class BallotAuthorization implements EntityAuthorization {

	/**
	 * The ballot permissions.
	 */
	private List<String> ballotPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return ballotPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("ballot")
	public void setEntityPermissions(final List<String> entityPermissions) {
		ballotPermissions = entityPermissions;
	}
}
