/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.TenantExportResource;

/**
 * The Class TenantExportResourceBuilder.
 */
@Component
class TenantExportResourceBuilder {

	/**
	 * Builds the tenant export resource.
	 *
	 * @param exportData the export data
	 * @return the tenant export resource
	 */
	public TenantExportResource build(final ExportData exportData) {

		LogUtil.info("Building TenantExportResource...");

		final Tenant tenant = exportData.getTenant();

		if (tenant == null) {
			LogUtil.error("No Tenant found");
			return null;
		}

		final TenantExportResource tenantExportResource = new TenantExportResource();

		tenantExportResource.setTenantId(tenant.getId());
		tenantExportResource.setTenantDefaultName(tenant.getName());

		return tenantExportResource;
	}
}
