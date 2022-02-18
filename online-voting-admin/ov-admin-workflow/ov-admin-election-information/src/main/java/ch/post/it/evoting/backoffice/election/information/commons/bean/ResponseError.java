/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.bean;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class Error.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseError implements Serializable {

	/**
	 * serialVersionUID
	 */
	private static final long serialVersionUID = 2810513222972717110L;

	/**
	 * The resource.
	 */
	@JsonProperty("resource")
	private String resource;

	/**
	 * The field.
	 */
	@JsonProperty("field")
	private String field;

	/**
	 * The value.
	 */
	@JsonProperty("value")
	private String value;

	/**
	 * The code.
	 */
	@JsonProperty("code")
	private String code;

	/**
	 * The message.
	 */
	@JsonProperty("message")
	private String message;

	/**
	 * The line number.
	 */
	@JsonProperty("lineNumber")
	private Integer lineNumber;

	/**
	 * The column number.
	 */
	@JsonProperty("columnNumber")
	private Integer columnNumber;

	/**
	 * Creates the error.
	 *
	 * @param resource the resource
	 * @param field    the field
	 * @param code     the code
	 * @param message  the message
	 * @return the response error
	 */
	public static ResponseError createError(final String resource, final String field, final String code, final String message) {
		final ResponseError error = new ResponseError();
		error.setResource(resource);
		error.setField(field);
		error.setCode(code);
		error.setMessage(message);
		return error;
	}

	/**
	 * Creates the error.
	 *
	 * @param resource the resource
	 * @param field    the field
	 * @param code     the code
	 * @return the response error
	 */
	public static ResponseError createError(final String resource, final String field, final String code) {
		final ResponseError error = new ResponseError();
		error.setResource(resource);
		error.setField(field);
		error.setCode(code);
		return error;
	}

	/**
	 * Creates the error.
	 *
	 * @param resource the resource
	 * @param field    the field
	 * @param value    the value
	 * @param code     the code
	 * @param message  the message
	 * @return the response error
	 */
	public static ResponseError createError(final String resource, final String field, final String value, final String code, final String message) {
		final ResponseError error = new ResponseError();
		error.setResource(resource);
		error.setField(field);
		error.setValue(value);
		error.setCode(code);
		error.setMessage(message);
		return error;
	}

	/**
	 * Creates the error.
	 *
	 * @param resource     the resource
	 * @param lineNumber   the line number
	 * @param columnNumber the column number
	 * @param code         the code
	 * @param message      the message
	 * @return the response error
	 */
	public static ResponseError createError(final String resource, final int lineNumber, final int columnNumber, final String code,
			final String message) {
		final ResponseError error = new ResponseError();
		error.setResource(resource);
		error.setLineNumber(lineNumber);
		error.setColumnNumber(columnNumber);
		error.setCode(code);
		error.setMessage(message);
		return error;
	}

	/**
	 * Gets the resource.
	 *
	 * @return Returns the resource.
	 */
	public String getResource() {
		return resource;
	}

	/**
	 * Sets the resource.
	 *
	 * @param resource The resource to set.
	 */
	public void setResource(final String resource) {
		this.resource = resource;
	}

	/**
	 * Gets the field.
	 *
	 * @return Returns the field.
	 */
	public String getField() {
		return field;
	}

	/**
	 * Sets the field.
	 *
	 * @param field The field to set.
	 */
	public void setField(final String field) {
		this.field = field;
	}

	/**
	 * Gets the code.
	 *
	 * @return Returns the code.
	 */
	public String getCode() {
		return code;
	}

	/**
	 * Sets the code.
	 *
	 * @param code The code to set.
	 */
	public void setCode(final String code) {
		this.code = code;
	}

	/**
	 * Gets the message.
	 *
	 * @return the message
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Sets the message.
	 *
	 * @param message the message to set
	 */
	public void setMessage(final String message) {
		this.message = message;
	}

	/**
	 * Gets the value.
	 *
	 * @return Returns the value.
	 */
	public String getValue() {
		return value;
	}

	/**
	 * Sets the value.
	 *
	 * @param value The value to set.
	 */
	public void setValue(final String value) {
		this.value = value;
	}

	/**
	 * Gets the line number.
	 *
	 * @return Returns the lineNumber.
	 */
	public Integer getLineNumber() {
		return lineNumber;
	}

	/**
	 * Sets the line number.
	 *
	 * @param lineNumber The lineNumber to set.
	 */
	public void setLineNumber(final Integer lineNumber) {
		this.lineNumber = lineNumber;
	}

	/**
	 * Gets the column number.
	 *
	 * @return Returns the columnNumber.
	 */
	public Integer getColumnNumber() {
		return columnNumber;
	}

	/**
	 * Sets the column number.
	 *
	 * @param columnNumber The columnNumber to set.
	 */
	public void setColumnNumber(final Integer columnNumber) {
		this.columnNumber = columnNumber;
	}

}
