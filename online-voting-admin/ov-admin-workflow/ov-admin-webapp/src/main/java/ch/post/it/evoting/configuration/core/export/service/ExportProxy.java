/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.service;

import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;

/**
 * The Interface ExportProxy.
 */
public interface ExportProxy {

	/**
	 * Gets the export of election events.
	 *
	 * @param tenantId the tenant id
	 * @return the export of election events
	 */
	SDMTenantExportResource getExportOfElectionEvents(final String tenantId);
}
