/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.resource;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class BlockEntitiesResponse.
 */
@JsonInclude(Include.NON_NULL)
public class BlockEntitiesResponse {

	/**
	 * The ids not blocked.
	 */
	private final List<String> idsNotBlocked = new ArrayList<String>();
	/**
	 * The resource type.
	 */
	private String resourceType;
	/**
	 * The number of entities not blocked.
	 */
	private int numberOfEntitiesNotBlocked;
	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the resource type.
	 *
	 * @return Returns the resourceType.
	 */
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * Sets the resource type.
	 *
	 * @param resourceType The resourceType to set.
	 */
	public void setResourceType(final String resourceType) {
		this.resourceType = resourceType;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

	/**
	 * Sets the errors.
	 *
	 * @param errors The errors to set.
	 */
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

	/**
	 * Gets the number of entities not blocked.
	 *
	 * @return Returns the numberOfEntitiesNotBlocked.
	 */
	public int getNumberOfEntitiesNotBlocked() {
		return numberOfEntitiesNotBlocked;
	}

	/**
	 * Sets the number of entities not blocked.
	 *
	 * @param numberOfEntitiesNotBlocked The numberOfEntitiesNotBlocked to set.
	 */
	public void setNumberOfEntitiesNotBlocked(final int numberOfEntitiesNotBlocked) {
		this.numberOfEntitiesNotBlocked = numberOfEntitiesNotBlocked;
	}

	/**
	 * Gets the ids not blocked.
	 *
	 * @return Returns the idsNotBlocked.
	 */
	public List<String> getIdsNotBlocked() {
		return idsNotBlocked;
	}

}
