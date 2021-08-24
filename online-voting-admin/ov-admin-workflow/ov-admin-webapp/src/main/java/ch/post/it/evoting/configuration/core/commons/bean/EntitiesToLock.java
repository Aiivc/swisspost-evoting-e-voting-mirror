/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class EntitiesToLock.
 */
public class EntitiesToLock {

	/**
	 * The entity ids.
	 */
	private List<String> idsToLock = new ArrayList<String>();

	/**
	 * The ignore deleted.
	 */
	private boolean ignoreDeleted;

	/**
	 * The ignore not bound to locked entities.
	 */
	private boolean ignoreNotBoundToLockedEntities;

	/**
	 * The ignore incomplete.
	 */
	private boolean ignoreMissingFields;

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
	 * Gets the ids to lock.
	 *
	 * @return Returns the idsToLock.
	 */
	public List<String> getIdsToLock() {
		return idsToLock;
	}

	/**
	 * Sets the ids to lock.
	 *
	 * @param idsToLock The idsToLock to set.
	 */
	public void setIdsToLock(final List<String> idsToLock) {
		this.idsToLock = idsToLock;
	}

	/**
	 * Checks if is ignore missing fields.
	 *
	 * @return Returns the ignoreMissingFields.
	 */
	public boolean isIgnoreMissingFields() {
		return ignoreMissingFields;
	}

	/**
	 * Sets the ignore missing fields.
	 *
	 * @param ignoreMissingFields The ignoreMissingFields to set.
	 */
	public void setIgnoreMissingFields(final boolean ignoreMissingFields) {
		this.ignoreMissingFields = ignoreMissingFields;
	}

	/**
	 * Checks if is ignore not bound to locked entities.
	 *
	 * @return Returns the ignoreNotBoundToLockedEntities.
	 */
	public boolean isIgnoreNotBoundToLockedEntities() {
		return ignoreNotBoundToLockedEntities;
	}

	/**
	 * Sets the ignore not bound to locked entities.
	 *
	 * @param ignoreNotBoundToLockedEntities The ignoreNotBoundToLockedEntities to set.
	 */
	public void setIgnoreNotBoundToLockedEntities(final boolean ignoreNotBoundToLockedEntities) {
		this.ignoreNotBoundToLockedEntities = ignoreNotBoundToLockedEntities;
	}
}
