/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)

public class MixDecryptEntitiesResponse {

	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The ids not ready.
	 */
	private List<String> idsNotReady = new ArrayList<String>();

	/**
	 * The ids not found.
	 */
	private List<String> idsNotFound = new ArrayList<String>();

	/**
	 * The ids ready.
	 */
	private List<String> idsReady = new ArrayList<String>();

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
	 * Gets the ids not found.
	 *
	 * @return the ids not found
	 */
	public List<String> getIdsNotFound() {
		return idsNotFound;
	}

	/**
	 * Sets the ids not found.
	 *
	 * @param idsNotFound the new ids not found
	 */
	public void setIdsNotFound(final List<String> idsNotFound) {
		this.idsNotFound = idsNotFound;
	}

	public List<String> getIdsReady() {
		return idsReady;
	}

	public void setIdsReady(final List<String> idsReady) {
		this.idsReady = idsReady;
	}

}
