/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class HasBindingsResponse.
 */
public class HasBindingsResponse {

	/**
	 * The resource type.
	 */
	private String resourceType;

	/**
	 * The has bindings.
	 */
	private Boolean hasBindings;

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
	public void setResourceType(String resourceType) {
		this.resourceType = resourceType;
	}

	/**
	 * Gets the checks for bindings.
	 *
	 * @return the hasBindings
	 */
	public Boolean getHasBindings() {
		return hasBindings;
	}

	/**
	 * Sets the checks for bindings.
	 *
	 * @param hasBindings the hasBindings to set
	 */
	public void setHasBindings(Boolean hasBindings) {
		this.hasBindings = hasBindings;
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
	public void setErrors(List<ResponseError> errors) {
		this.errors = errors;
	}

}
