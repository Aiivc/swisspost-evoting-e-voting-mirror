/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.ElectoralAuthorityExportResource;

/**
 * The Class ElectoralAuthorityExportResourceListBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectoralAuthorityExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityExportResourceListBuilder classUnderTest = new ElectoralAuthorityExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;

	/**
	 * Test build.
	 */
	@Test
	public void testBuild() {

		/* Preparation */
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("bbId");
		electoralAuthority.setTitle("title");
		electoralAuthority.setDescription("description");
		electoralAuthority.setAlias("alias");
		electoralAuthority.setMinimumThreshold(2);
		electoralAuthority.setStatus(Status.LOCKED);
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("eeId");
		electoralAuthority.setElectionEvent(ee);

		final ElectoralBoardMember member1 = new ElectoralBoardMember();
		member1.setName("Panos");
		member1.setOrder(0);
		final ElectoralBoardMember member2 = new ElectoralBoardMember();
		member2.setName("Nikos");
		member2.setOrder(1);

		electoralAuthority.getElectoralBoardMembers().add(member2);
		electoralAuthority.getElectoralBoardMembers().add(member1);

		final List<ElectoralAuthority> administrationAuthorities = new ArrayList<ElectoralAuthority>();

		administrationAuthorities.add(electoralAuthority);

		final ExportData exportData = new ExportData();
		exportData.getElectoralAuthorities().add(electoralAuthority);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<ElectoralAuthorityExportResource> electoralAuthorityExportResources = classUnderTest.build(exportData);

		/* Verifications */
		final ElectoralAuthorityExportResource electoralAuthorityExportResource = electoralAuthorityExportResources.get(0);

		assertEquals("bbId", electoralAuthorityExportResource.getId());
		assertEquals("title", electoralAuthorityExportResource.getDefaultTitle());
		assertEquals("description", electoralAuthorityExportResource.getDefaultDescription());
		assertEquals("alias", electoralAuthorityExportResource.getAlias());
		assertEquals("2", electoralAuthorityExportResource.getMinimumThreshold());
		assertEquals("Panos", electoralAuthorityExportResource.getElectoralBoard().get(0));
		assertEquals("Nikos", electoralAuthorityExportResource.getElectoralBoard().get(1));
	}
}
