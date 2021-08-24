/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class UnlockEntitiesResponse.
 */
@JsonInclude(Include.NON_NULL)
public class UnlockEntitiesResponse {
	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The entities not unlocked.
	 */
	private List<? extends Object> entitiesNotUnlocked;

	/**
	 * The number of entities not found.
	 */
	private int numberOfEntitiesNotFound;

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Gets the resource type.
	 *
	 * @return the resourceType
	 */
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * Sets the resource type.
	 *
	 * @param resourceType the resourceType to set
	 */
	public void setResourceType(final String resourceType) {
		this.resourceType = resourceType;
	}

	/**
	 * Gets the errors.
	 *
	 * @return the errors
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

	/**
	 * Sets the errors.
	 *
	 * @param errors the errors to set
	 */
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

	/**
	 * Gets the entities not locked.
	 *
	 * @return Returns the entitiesNotLocked.
	 */
	public List<? extends Object> getEntitiesNotUnlocked() {
		return entitiesNotUnlocked;
	}

	/**
	 * Sets the entities not unlocked.
	 *
	 * @param entitiesNotUnlocked the new entities not unlocked
	 */
	public void setEntitiesNotUnlocked(final List<? extends Object> entitiesNotUnlocked) {
		this.entitiesNotUnlocked = entitiesNotUnlocked;
	}

	/**
	 * Gets the number of entities not found.
	 *
	 * @return Returns the numberOfEntitiesNotFound.
	 */
	public int getNumberOfEntitiesNotFound() {
		return numberOfEntitiesNotFound;
	}

	/**
	 * Sets the number of entities not found.
	 *
	 * @param numberOfEntitiesNotFound The numberOfEntitiesNotFound to set.
	 */
	public void setNumberOfEntitiesNotFound(final int numberOfEntitiesNotFound) {
		this.numberOfEntitiesNotFound = numberOfEntitiesNotFound;
	}
}
