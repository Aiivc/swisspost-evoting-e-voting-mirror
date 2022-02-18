/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class HasBindingsData.
 */
public class HasBindingsData {

	/**
	 * The has bindings.
	 */
	private Boolean hasBindings;

	/**
	 * The errors.
	 */
	private List<ResponseError> errors = new ArrayList<ResponseError>();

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
	public void setHasBindings(final Boolean hasBindings) {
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
	public void setErrors(final List<ResponseError> errors) {
		this.errors = errors;
	}

}
