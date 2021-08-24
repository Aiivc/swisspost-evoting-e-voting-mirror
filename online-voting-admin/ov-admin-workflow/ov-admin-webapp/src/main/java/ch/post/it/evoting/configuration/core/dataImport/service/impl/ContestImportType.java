/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

/**
 * The Enum ContestImportType.
 */
public enum ContestImportType {

	/**
	 * The votation.
	 */
	VOTATION("dd_contest");

	/**
	 * The value.
	 */
	private final String value;

	/**
	 * Instantiates a new contest import type.
	 *
	 * @param value the value
	 */
	ContestImportType(final String value) {
		this.value = value;
	}

	/**
	 * Gets the value.
	 *
	 * @return Returns the value.
	 */
	public String getValue() {
		return value;
	}
}
