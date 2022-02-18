/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.Map;

/**
 * The Class PropRepPartyListImport.
 */
public class PartyListImport {

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The is blank.
	 */
	private String isBlank;

	/**
	 * The information.
	 */
	private Map<String, String> information;

	/**
	 * Gets the alias.
	 *
	 * @return Returns the alias.
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias The alias to set.
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the information.
	 *
	 * @return Returns the information.
	 */
	public Map<String, String> getInformation() {
		return information;
	}

	/**
	 * Sets the information.
	 *
	 * @param information The information to set.
	 */
	public void setInformation(final Map<String, String> information) {
		this.information = information;
	}

	/**
	 * Gets the checks if is blank.
	 *
	 * @return Returns the isBlank.
	 */
	public String getIsBlank() {
		return isBlank;
	}

	/**
	 * Sets the checks if is blank.
	 *
	 * @param isBlank The isBlank to set.
	 */
	public void setIsBlank(final String isBlank) {
		this.isBlank = isBlank;
	}
}
