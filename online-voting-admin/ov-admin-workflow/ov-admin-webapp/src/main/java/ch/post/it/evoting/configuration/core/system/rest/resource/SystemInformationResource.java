/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.system.rest.resource;

/**
 * The Class SystemInformationResource.
 */
public class SystemInformationResource {

	/**
	 * The system version.
	 */
	private String systemVersion;

	/**
	 * Gets the system version.
	 *
	 * @return Returns the systemVersion.
	 */
	public String getSystemVersion() {
		return systemVersion;
	}

	/**
	 * Sets the system version.
	 *
	 * @param systemVersion The systemVersion to set.
	 */
	public void setSystemVersion(final String systemVersion) {
		this.systemVersion = systemVersion;
	}
}
