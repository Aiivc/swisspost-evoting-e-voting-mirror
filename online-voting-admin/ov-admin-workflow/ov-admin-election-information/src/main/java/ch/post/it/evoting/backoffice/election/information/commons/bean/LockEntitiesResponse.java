/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class LockEntitiesResponse.
 */
@JsonInclude(Include.NON_NULL)
public class LockEntitiesResponse {

	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The number of entities not found.
	 */
	private int numberOfEntitiesNotFound;

	/**
	 * The number of entities locked
	 **/
	private int numberOfEntitiesLocked;

	/**
	 * The number of entities not ready.
	 */
	private int numberOfEntitiesNotReady;

	/**
	 * The ids not ready.
	 */
	private List<String> idsNotReady;

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * The total entities.
	 */
	private int totalEntities;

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

	/**
	 * Gets the number of entities not ready.
	 *
	 * @return the numberOfEntitiesNotReady
	 */
	public int getNumberOfEntitiesNotReady() {
		return numberOfEntitiesNotReady;
	}

	/**
	 * Sets the number of entities not ready.
	 *
	 * @param numberOfEntitiesNotReady the numberOfEntitiesNotReady to set
	 */
	public void setNumberOfEntitiesNotReady(final int numberOfEntitiesNotReady) {
		this.numberOfEntitiesNotReady = numberOfEntitiesNotReady;
	}

	/**
	 * Gets the ids not ready.
	 *
	 * @return the ids not ready
	 */
	public List<String> getIdsNotReady() {
		return idsNotReady;
	}

	/**
	 * Sets the ids not ready.
	 *
	 * @param idsNotReady the new ids not ready
	 */
	public void setIdsNotReady(final List<String> idsNotReady) {
		this.idsNotReady = idsNotReady;
	}

	/**
	 * Gets the total entities.
	 *
	 * @return Returns the totalEntities.
	 */
	public int getTotalEntities() {
		return totalEntities;
	}

	/**
	 * Sets the total entities.
	 *
	 * @param totalEntities The totalEntities to set.
	 */
	public void setTotalEntities(final int totalEntities) {
		this.totalEntities = totalEntities;
	}

	public int getNumberOfEntitiesLocked() {
		return numberOfEntitiesLocked;
	}

	public void setNumberOfEntitiesLocked(int numberOfEntitiesLocked) {
		this.numberOfEntitiesLocked = numberOfEntitiesLocked;
	}
}
