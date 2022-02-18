/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.export.rest.resource.TenantExportResource;

/**
 * The Class TenantExportResourceBuilderTest.
 */
public class TenantExportResourceBuilderTest {

	/**
	 * The class under test.
	 */
	private final TenantExportResourceBuilder classUnderTest = new TenantExportResourceBuilder();

	/**
	 * Test build.
	 */
	@Test
	public void testBuild() {

		/* Preparation */
		Tenant tenant = new Tenant();
		tenant.setId("myID");
		tenant.setName("name");

		ExportData exportData = new ExportData();
		exportData.setTenant(tenant);

		/* Execution */
		TenantExportResource tenantExportResource = classUnderTest.build(exportData);

		/* Verifications */

		assertEquals("myID", tenantExportResource.getTenantId());
		assertEquals("name", tenantExportResource.getTenantDefaultName());
	}
}
