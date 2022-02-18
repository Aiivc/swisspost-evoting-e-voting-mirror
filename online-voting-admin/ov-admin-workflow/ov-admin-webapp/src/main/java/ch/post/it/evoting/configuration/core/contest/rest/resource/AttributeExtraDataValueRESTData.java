/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.resource;

/**
 * The value associated to an <tt>ExtraDataTypeValue</tt>
 */
public class AttributeExtraDataValueRESTData {

	/**
	 * The id.
	 */
	private String id;

	/**
	 * The text.
	 */
	private String text;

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
	 * Gets the text.
	 *
	 * @return Returns the text.
	 */
	public String getText() {
		return text;
	}

	public void setText(final String text) {
		this.text = text;
	}
}
