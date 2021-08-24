/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * The Class ContestClauseResource.
 */
@JsonInclude(Include.NON_NULL)
public class ContestClauseResource {

	/**
	 * The id.
	 */
	private String id;

	/**
	 * The id of the option attribute this clause refers to.
	 */
	private String refersTo;

	/**
	 * The type.
	 */
	private String type;

	/**
	 * The value.
	 */
	private Integer value;

	/**
	 * The type of the option attribute this clause is related to.
	 */
	@JsonIgnore
	private String refersToType;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the refers to.
	 *
	 * @return Returns the refersTo.
	 */
	public String getRefersTo() {
		return refersTo;
	}

	/**
	 * Sets the refers to.
	 *
	 * @param refersTo The refersTo to set.
	 */
	public void setRefersTo(final String refersTo) {
		this.refersTo = refersTo;
	}

	/**
	 * Gets the type.
	 *
	 * @return Returns the type.
	 */
	public String getType() {
		return type;
	}

	/**
	 * Sets the type.
	 *
	 * @param type The type to set.
	 */
	public void setType(final String type) {
		this.type = type;
	}

	/**
	 * Gets the value.
	 *
	 * @return Returns the value.
	 */
	public Integer getValue() {
		return value;
	}

	/**
	 * Sets the value.
	 *
	 * @param value The value to set.
	 */
	public void setValue(final Integer value) {
		this.value = value;
	}

	public String getRefersToType() {
		return refersToType;
	}

	public void setRefersToType(final String refersToType) {
		this.refersToType = refersToType;
	}
}
