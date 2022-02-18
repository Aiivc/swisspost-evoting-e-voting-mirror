/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application.exception;

/**
 * The Interface SystemException.
 */
public abstract class SystemException extends RuntimeException {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -7220224460375852049L;

	/**
	 * Instantiates a new system exception.
	 *
	 * @param message the message
	 */
	public SystemException(final String message) {
		super(message);
	}

	/**
	 * Gets the resource.
	 *
	 * @return the resource
	 */
	public abstract String getResource();

	/**
	 * Sets the resource.
	 *
	 * @param resource the new resource
	 */
	public abstract void setResource(String resource);

	/**
	 * Gets the field.
	 *
	 * @return the field
	 */
	public abstract String getField();

	/**
	 * Sets the field.
	 *
	 * @param field the new field
	 */
	public abstract void setField(String field);

	/**
	 * Gets the code.
	 *
	 * @return the code
	 */
	public abstract String getCode();

	/**
	 * Sets the code.
	 *
	 * @param code the new code
	 */
	public abstract void setCode(String code);
}
