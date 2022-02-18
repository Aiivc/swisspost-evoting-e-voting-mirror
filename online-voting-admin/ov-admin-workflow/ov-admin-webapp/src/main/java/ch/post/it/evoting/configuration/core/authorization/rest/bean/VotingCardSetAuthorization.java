/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class VotingCardSetAuthorization.
 */
public class VotingCardSetAuthorization implements EntityAuthorization {

	/**
	 * The voting card set permissions.
	 */
	private List<String> votingCardSetPermissions;

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	@Override
	public List<String> getEntityPermissions() {
		return votingCardSetPermissions;
	}

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	@Override
	@JsonProperty("votingCardSet")
	public void setEntityPermissions(final List<String> entityPermissions) {
		votingCardSetPermissions = entityPermissions;
	}
}
