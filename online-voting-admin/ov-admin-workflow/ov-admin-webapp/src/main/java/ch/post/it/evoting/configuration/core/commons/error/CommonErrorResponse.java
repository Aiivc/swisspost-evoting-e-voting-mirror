/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.error;

/**
 * The Class CommonErrorResponse.
 */
public class CommonErrorResponse {

	/**
	 * The message.
	 */
	private String message;

	/**
	 * The error code.
	 */
	private String errorCode;

	/**
	 * Gets the message.
	 *
	 * @return Returns the message.
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Sets the message.
	 *
	 * @param message The message to set.
	 */
	public void setMessage(final String message) {
		this.message = message;
	}

	/**
	 * Gets the error code.
	 *
	 * @return Returns the errorCode.
	 */
	public String getErrorCode() {
		return errorCode;
	}

	/**
	 * Sets the error code.
	 *
	 * @param errorCode The errorCode to set.
	 */
	public void setErrorCode(final String errorCode) {
		this.errorCode = errorCode;
	}
}
