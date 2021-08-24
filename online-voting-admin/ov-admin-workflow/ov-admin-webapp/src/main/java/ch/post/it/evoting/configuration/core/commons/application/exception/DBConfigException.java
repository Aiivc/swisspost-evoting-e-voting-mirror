/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application.exception;

/**
 * The Class DBConfigException.
 */
public class DBConfigException extends SystemException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 6630956370122196576L;

	/**
	 * The resource.
	 */
	private String resource;

	/**
	 * The field.
	 */
	private String field;

	/**
	 * The code.
	 */
	private String code;

	/**
	 * Instantiates a new DB config exception.
	 *
	 * @param message the message
	 */
	public DBConfigException(final String message) {
		super(message);
	}

	/**
	 * Gets the resource.
	 *
	 * @return Returns the resource.
	 */
	@Override
	public String getResource() {
		return resource;
	}

	/**
	 * Sets the resource.
	 *
	 * @param resource The resource to set.
	 */
	@Override
	public void setResource(final String resource) {
		this.resource = resource;
	}

	/**
	 * Gets the field.
	 *
	 * @return Returns the field.
	 */
	@Override
	public String getField() {
		return field;
	}

	/**
	 * Sets the field.
	 *
	 * @param field The field to set.
	 */
	@Override
	public void setField(final String field) {
		this.field = field;
	}

	/**
	 * Gets the code.
	 *
	 * @return Returns the code.
	 */
	@Override
	public String getCode() {
		return code;
	}

	/**
	 * Sets the code.
	 *
	 * @param code The code to set.
	 */
	@Override
	public void setCode(final String code) {
		this.code = code;
	}
}
