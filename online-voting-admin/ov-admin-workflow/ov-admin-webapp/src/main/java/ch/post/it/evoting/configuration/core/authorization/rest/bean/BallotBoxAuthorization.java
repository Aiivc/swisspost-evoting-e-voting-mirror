/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class BallotBoxAuthorization.
 */
public class BallotBoxAuthorization implements EntityAuthorization {

	/**
	 * The ballot box permissions.
	 */
	private List<String> ballotBoxPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return ballotBoxPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("ballotBox")
	public void setEntityPermissions(final List<String> entityPermissions) {
		ballotBoxPermissions = entityPermissions;
	}
}
