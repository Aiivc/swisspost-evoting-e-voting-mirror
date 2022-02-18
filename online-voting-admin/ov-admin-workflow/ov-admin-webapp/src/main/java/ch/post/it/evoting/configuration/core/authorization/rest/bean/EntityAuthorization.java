/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

import java.util.List;

/**
 * The Interface EntityAuthorization.
 */
public interface EntityAuthorization {

	/**
	 * Gets the entity permissions.
	 *
	 * @return the entity permissions
	 */
	List<String> getEntityPermissions();

	/**
	 * Sets the entity permissions.
	 *
	 * @param entityPermissions the new entity permissions
	 */
	void setEntityPermissions(List<String> entityPermissions);
}
