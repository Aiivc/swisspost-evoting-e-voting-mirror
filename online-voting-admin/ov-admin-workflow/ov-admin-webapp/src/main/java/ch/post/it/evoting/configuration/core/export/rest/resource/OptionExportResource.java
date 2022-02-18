/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class OptionExportResource.
 */
@JsonInclude(Include.NON_NULL)
public class OptionExportResource {

	/**
	 * The attribute.
	 */
	String attribute;
	/**
	 * The option id.
	 */
	private String id;
	/**
	 * The representation.
	 */
	private String representation;

	/**
	 * Gets the option id.
	 *
	 * @return the optionId
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the option id.
	 *
	 * @param optionId the optionId to set
	 */
	public void setId(final String optionId) {
		id = optionId;
	}

	/**
	 * Gets the representation.
	 *
	 * @return the representation
	 */
	public String getRepresentation() {
		return representation;
	}

	/**
	 * Sets the representation.
	 *
	 * @param representation the representation to set
	 */
	public void setRepresentation(final String representation) {
		this.representation = representation;
	}

	/**
	 * Gets the attributes.
	 *
	 * @return the attributes
	 */
	public String getAttribute() {
		return attribute;
	}

	public void setAttribute(final String attribute) {
		this.attribute = attribute;
	}
}
