/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

/**
 * The Class TenantExportResource.
 */
public class TenantExportResource {

	/**
	 * The tenant id.
	 */
	private String tenantId;

	/**
	 * The tenant default name.
	 */
	private String tenantDefaultName;

	/**
	 * Gets the tenant id.
	 *
	 * @return the tenantId
	 */
	public String getTenantId() {
		return tenantId;
	}

	/**
	 * Sets the tenant id.
	 *
	 * @param tenantId the tenantId to set
	 */
	public void setTenantId(final String tenantId) {
		this.tenantId = tenantId;
	}

	/**
	 * Gets the tenant default name.
	 *
	 * @return the tenant default name
	 */
	public String getTenantDefaultName() {
		return tenantDefaultName;
	}

	/**
	 * Sets the tenant default name.
	 *
	 * @param defaultName the new tenant default name
	 */
	public void setTenantDefaultName(final String defaultName) {
		tenantDefaultName = defaultName;
	}

}
