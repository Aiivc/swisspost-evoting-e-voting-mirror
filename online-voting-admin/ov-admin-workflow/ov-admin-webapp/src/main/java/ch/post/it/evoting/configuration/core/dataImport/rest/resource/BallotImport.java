/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

import java.util.List;

/**
 * The Class BallotImport.
 */
public class BallotImport {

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
	 * The contests.
	 */
	private List<ImportedObjectRelation> contests;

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
	 * Gets the contests.
	 *
	 * @return Returns the contests.
	 */
	public List<ImportedObjectRelation> getContests() {
		return contests;
	}

	/**
	 * Sets the contests.
	 *
	 * @param contests The contests to set.
	 */
	public void setContests(final List<ImportedObjectRelation> contests) {
		this.contests = contests;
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
