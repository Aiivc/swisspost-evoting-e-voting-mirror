/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.AdministrationAuthorityExportResource;

public class AdministrationAuthorityExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityExportResourceListBuilder classUnderTest = new AdministrationAuthorityExportResourceListBuilder();
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test build.
	 */
	@Test
	public void testBuild() {

		/* Preparation */
		AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("aaID");
		administrationAuthority.setTitle("title");
		administrationAuthority.setDescription("description");
		administrationAuthority.setAlias("alias");
		administrationAuthority.setMinimumThreshold(2);
		administrationAuthority.setStatus(Status.LOCKED);

		AdministrationBoardMember member1 = new AdministrationBoardMember();
		member1.setName("Panos");
		member1.setOrder(0);
		AdministrationBoardMember member2 = new AdministrationBoardMember();
		member2.setName("Nikos");
		member2.setOrder(1);

		administrationAuthority.getAdministrationBoardMembers().add(member2);
		administrationAuthority.getAdministrationBoardMembers().add(member1);

		List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();

		administrationAuthorities.add(administrationAuthority);

		ExportData exportData = new ExportData();
		exportData.getAdministrationAuthorities().add(administrationAuthority);

		GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		List<AdministrationAuthorityExportResource> administrationAuthorityExportResources = classUnderTest.build(exportData);

		/* Verifications */
		AdministrationAuthorityExportResource administrationAuthorityExportResource = administrationAuthorityExportResources.get(0);

		assertEquals("aaID", administrationAuthorityExportResource.getId());
		assertEquals("title", administrationAuthorityExportResource.getDefaultTitle());
		assertEquals("description", administrationAuthorityExportResource.getDefaultDescription());
		assertEquals("alias", administrationAuthorityExportResource.getAlias());
		assertEquals("2", administrationAuthorityExportResource.getMinimumThreshold());
		assertEquals("Panos", administrationAuthorityExportResource.getAdministrationBoard().get(0));
		assertEquals("Nikos", administrationAuthorityExportResource.getAdministrationBoard().get(1));
	}

}
