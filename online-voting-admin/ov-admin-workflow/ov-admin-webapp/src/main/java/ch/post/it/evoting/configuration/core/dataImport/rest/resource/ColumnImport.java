/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class ColumnImport.
 */
public class ColumnImport {

	/**
	 * The header.
	 */
	private String header;

	/**
	 * The mandatory.
	 */
	private String mandatory;

	/**
	 * Gets the header.
	 *
	 * @return Returns the header.
	 */
	public String getHeader() {
		return header;
	}

	/**
	 * Sets the header.
	 *
	 * @param header The header to set.
	 */
	public void setHeader(final String header) {
		this.header = header;
	}

	/**
	 * Gets the mandatory.
	 *
	 * @return Returns the mandatory.
	 */
	public String getMandatory() {
		return mandatory;
	}

	/**
	 * Sets the mandatory.
	 *
	 * @param mandatory The mandatory to set.
	 */
	public void setMandatory(final String mandatory) {
		this.mandatory = mandatory;
	}
}
