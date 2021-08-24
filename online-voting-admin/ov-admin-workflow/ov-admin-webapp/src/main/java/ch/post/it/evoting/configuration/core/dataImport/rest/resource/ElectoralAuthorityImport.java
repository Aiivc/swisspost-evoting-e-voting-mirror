/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;

/**
 * The Class ElectoralAuthorityImport.
 */
public class ElectoralAuthorityImport {

	/**
	 * The entity id.
	 */
	private String entityId;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The description.
	 */
	private String description;

	/**
	 * The minimum threshold.
	 */
	private String minimumThreshold;

	/**
	 * The electoral board.
	 */
	private List<String> electoralBoard;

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
	 * Gets the title.
	 *
	 * @return Returns the title.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title The title to set.
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the description.
	 *
	 * @return Returns the description.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Sets the description.
	 *
	 * @param description The description to set.
	 */
	public void setDescription(final String description) {
		this.description = description;
	}

	/**
	 * Gets the minimum threshold.
	 *
	 * @return Returns the minimumThreshold.
	 */
	public String getMinimumThreshold() {
		return minimumThreshold;
	}

	/**
	 * Sets the minimum threshold.
	 *
	 * @param minimumThreshold The minimumThreshold to set.
	 */
	public void setMinimumThreshold(final String minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
	}

	/**
	 * Gets the electoral board.
	 *
	 * @return Returns the electoralBoard.
	 */
	public List<String> getElectoralBoard() {
		return electoralBoard;
	}

	/**
	 * Sets the electoral board.
	 *
	 * @param electoralBoard The electoralBoard to set.
	 */
	public void setElectoralBoard(final List<String> electoralBoard) {
		this.electoralBoard = electoralBoard;
	}

	/**
	 * Gets the entity id.
	 *
	 * @return Returns the entityId.
	 */
	public String getEntityId() {
		return entityId;
	}

	/**
	 * Sets the entity id.
	 *
	 * @param entityId The entityId to set.
	 */
	public void setEntityId(final String entityId) {
		this.entityId = entityId;
	}

}
