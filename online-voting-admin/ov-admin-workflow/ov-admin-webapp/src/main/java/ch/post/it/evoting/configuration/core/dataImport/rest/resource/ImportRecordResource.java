/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

/**
 * The Class ImportRecordResource.
 */
public class ImportRecordResource {

	/**
	 * The resource id.
	 */
	private String resourceId;

	/**
	 * The name.
	 */
	private String name;

	/**
	 * The log.
	 */
	private String log;

	/**
	 * The status.
	 */
	private String status;

	/**
	 * The modification date.
	 */
	private String modificationDate;

	/**
	 * Gets the resource id.
	 *
	 * @return Returns the resourceId.
	 */
	public String getResourceId() {
		return resourceId;
	}

	/**
	 * Sets the resource id.
	 *
	 * @param resourceId The resourceId to set.
	 */
	public void setResourceId(final String resourceId) {
		this.resourceId = resourceId;
	}

	/**
	 * Gets the name.
	 *
	 * @return Returns the name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name.
	 *
	 * @param name The name to set.
	 */
	public void setName(final String name) {
		this.name = name;
	}

	/**
	 * Gets the log.
	 *
	 * @return Returns the log.
	 */
	public String getLog() {
		return log;
	}

	/**
	 * Sets the log.
	 *
	 * @param log The log to set.
	 */
	public void setLog(final String log) {
		this.log = log;
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final String status) {
		this.status = status;
	}

	/**
	 * Gets the modification date.
	 *
	 * @return Returns the modificationDate.
	 */
	public String getModificationDate() {
		return modificationDate;
	}

	/**
	 * Sets the modification date.
	 *
	 * @param modificationDate The modificationDate to set.
	 */
	public void setModificationDate(final String modificationDate) {
		this.modificationDate = modificationDate;
	}
}
