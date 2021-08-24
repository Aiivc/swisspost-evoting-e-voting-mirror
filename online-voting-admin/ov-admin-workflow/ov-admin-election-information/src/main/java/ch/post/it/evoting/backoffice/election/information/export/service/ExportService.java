/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.export.service;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;

/**
 * The Interface ExportService.
 */
public interface ExportService {

	/**
	 * Gets the export for election events for tenant.
	 *
	 * @param tenantId the tenant id
	 * @return the export for election events for tenant
	 */
	ExportData getExportForElectionEventsForTenant(final String tenantId);
}
