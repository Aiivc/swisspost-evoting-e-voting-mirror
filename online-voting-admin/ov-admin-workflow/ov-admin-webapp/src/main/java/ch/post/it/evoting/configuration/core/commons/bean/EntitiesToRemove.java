/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.bean;

import java.util.List;

/**
 * The Class EntitiesToDelete.
 */
public class EntitiesToRemove {

	/**
	 * The entity ids.
	 */
	private List<String> idsToRemove;

	/**
	 * The ignore locked.
	 */
	private boolean ignoreLocked;

	/**
	 * Gets the ids to remove.
	 *
	 * @return Returns the idsToRemove.
	 */
	public List<String> getIdsToRemove() {
		return idsToRemove;
	}

	/**
	 * Sets the ids to remove.
	 *
	 * @param idsToRemove The idsToRemove to set.
	 */
	public void setIdsToRemove(final List<String> idsToRemove) {
		this.idsToRemove = idsToRemove;
	}

	/**
	 * Checks if is ignore locked.
	 *
	 * @return Returns the ignoreLocked.
	 */
	public boolean isIgnoreLocked() {
		return ignoreLocked;
	}

	/**
	 * Sets the ignore locked.
	 *
	 * @param ignoreLocked The ignoreLocked to set.
	 */
	public void setIgnoreLocked(final boolean ignoreLocked) {
		this.ignoreLocked = ignoreLocked;
	}

}
