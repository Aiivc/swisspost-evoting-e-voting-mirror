/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class EntitiesToUnlock.
 */
public class EntitiesToUnlock {
	/**
	 * The entity ids.
	 */
	private List<String> idsToUnlock = new ArrayList<String>();

	/**
	 * The ignore deleted.
	 */
	private boolean ignoreDeleted;

	/**
	 * Checks if is ignore deleted.
	 *
	 * @return Returns the ignoreDeleted.
	 */
	public boolean isIgnoreDeleted() {
		return ignoreDeleted;
	}

	/**
	 * Sets the ignore deleted.
	 *
	 * @param ignoreDeleted The ignoreDeleted to set.
	 */
	public void setIgnoreDeleted(final boolean ignoreDeleted) {
		this.ignoreDeleted = ignoreDeleted;
	}

	/**
	 * Gets the ids to unlock.
	 *
	 * @return Returns the idsToUnlock.
	 */
	public List<String> getIdsToUnlock() {
		return idsToUnlock;
	}

	/**
	 * Sets the ids to unlock.
	 *
	 * @param idsToUnlock The idsToUnlock to set.
	 */
	public void setIdsToUnlock(final List<String> idsToUnlock) {
		this.idsToUnlock = idsToUnlock;
	}

}
