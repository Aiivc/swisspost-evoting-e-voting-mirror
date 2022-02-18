/*
 * (c) Copyright 2022 Swiss Post Ltd.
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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.VotingCardSetExportResource;

/**
 * The Class VotingCardSetExportResourceListBuilderTest.
 */
public class VotingCardSetExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetExportResourceListBuilder classUnderTest = new VotingCardSetExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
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
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("myID");
		votingCardSet.setTitle("title");
		votingCardSet.setDescription("description");
		votingCardSet.setAlias("alias");
		votingCardSet.setRequestedVotingCardsNumber(200);
		votingCardSet.setStatus(Status.LOCKED);
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("eeId");
		votingCardSet.setElectionEvent(ee);

		final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();

		votingCardSets.add(votingCardSet);

		final ExportData exportData = new ExportData();
		exportData.getVotingCardSets().add(votingCardSet);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<VotingCardSetExportResource> votingCardSetExportResources = classUnderTest.build(exportData);

		/* Verifications */
		final VotingCardSetExportResource votingCardSetExportResource = votingCardSetExportResources.get(0);

		assertEquals("myID", votingCardSetExportResource.getId());
		assertEquals("title", votingCardSetExportResource.getDefaultTitle());
		assertEquals("description", votingCardSetExportResource.getDefaultDescription());
		assertEquals("alias", votingCardSetExportResource.getAlias());
		assertEquals(new Integer(200), votingCardSetExportResource.getNumberOfVotingCardsToGenerate());
	}
}
