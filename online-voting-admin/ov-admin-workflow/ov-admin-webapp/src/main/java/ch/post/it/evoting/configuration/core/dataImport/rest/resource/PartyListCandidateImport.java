/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.Map;

/**
 * The Class PartyListCandidateImport.
 */
public class PartyListCandidateImport {

	/**
	 * The alias.
	 */
	private String alias;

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
}
