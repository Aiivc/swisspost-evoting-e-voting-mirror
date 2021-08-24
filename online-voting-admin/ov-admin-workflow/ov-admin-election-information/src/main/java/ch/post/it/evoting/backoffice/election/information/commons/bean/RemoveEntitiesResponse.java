/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class RemoveElectoralAuthoritiesResponse.
 */
@JsonInclude(Include.NON_NULL)
public class RemoveEntitiesResponse {

	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * The number of locked entities.
	 */
	private int numberOfLockedEntities;

	/**
	 * The number of entities with locked children.
	 */
	private int numberOfEntitiesWithLockedChildren;

	/**
	 * The ids not deleted.
	 */
	private List<String> idsNotDeleted;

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
	 * Gets the number of locked entities.
	 *
	 * @return Returns the numberOfLockedEntities.
	 */
	public int getNumberOfLockedEntities() {
		return numberOfLockedEntities;
	}

	/**
	 * Sets the number of locked entities.
	 *
	 * @param numberOfLockedEntities The numberOfLockedEntities to set.
	 */
	public void setNumberOfLockedEntities(final int numberOfLockedEntities) {
		this.numberOfLockedEntities = numberOfLockedEntities;
	}

	/**
	 * Gets the number of entities with locked children.
	 *
	 * @return the numberOfEntitiesWithLockedChildren
	 */
	public int getNumberOfEntitiesWithLockedChildren() {
		return numberOfEntitiesWithLockedChildren;
	}

	/**
	 * Sets the number of entities with locked children.
	 *
	 * @param numberOfEntitiesWithLockedChildren the numberOfEntitiesWithLockedChildren to set
	 */
	public void setNumberOfEntitiesWithLockedChildren(final int numberOfEntitiesWithLockedChildren) {
		this.numberOfEntitiesWithLockedChildren = numberOfEntitiesWithLockedChildren;
	}

	/**
	 * Gets the ids not deleted.
	 *
	 * @return the idsNotDeleted
	 */
	public List<String> getIdsNotDeleted() {
		return idsNotDeleted;
	}

	/**
	 * Sets the ids not deleted.
	 *
	 * @param idsNotDeleted the idsNotDeleted to set
	 */
	public void setIdsNotDeleted(final List<String> idsNotDeleted) {
		this.idsNotDeleted = idsNotDeleted;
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

}
