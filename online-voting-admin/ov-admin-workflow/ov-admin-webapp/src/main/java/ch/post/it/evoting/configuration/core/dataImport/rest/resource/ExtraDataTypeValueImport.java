/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class ColumnImport.
 */
public class ExtraDataTypeValueImport {

	/**
	 * The type value name.
	 */
	private String name;

	/**
	 * The type value key.
	 */
	private String key;

	public String getName() {
		return name;
	}

	public void setName(final String name) {
		this.name = name;
	}

	public String getKey() {
		return key;
	}

	public void setKey(final String key) {
		this.key = key;
	}

}
