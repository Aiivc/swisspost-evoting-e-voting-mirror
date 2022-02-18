/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class ImportedObjectAlias.
 */
public class ImportedObjectRelation {

	/**
	 * The alias.
	 */
	private String entityId;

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
