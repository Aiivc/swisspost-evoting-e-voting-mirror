/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallotsId;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.BallotFieldTranslationExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.FieldTranslationExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.translation.TranslationExportResource;

/**
 * The Class TranslationExportResourceListBuilderTest.
 */
public class TranslationExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final TranslationExportResourceListBuilder classUnderTest = new TranslationExportResourceListBuilder();

	/** The mock translation export votation mapper. */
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
	 * Test build votation.
	 */
	@Test
	public void testBuildVotation() {

		/* Preparation */
		Contest contest = new Contest();
		contest.setLanguageTag("en-GB");
		contest.setId("myID");
		contest.setTitle("title");
		contest.setDescription("description");
		contest.setStatus(Status.LOCKED);

		Ballot ballot = new Ballot();
		ballot.setLanguageTag("en-GB");
		ballot.setId("bId");
		ballot.setTitle("title");
		ballot.setDescription("description");
		ballot.setStatus(Status.LOCKED);

		ContestsBallotsId primaryKey = new ContestsBallotsId();
		primaryKey.setBallot(ballot);
		primaryKey.setContest(contest);

		ContestsBallots cbs = new ContestsBallots();
		cbs.getPrimaryKey().setBallot(ballot);
		cbs.getPrimaryKey().setContest(contest);

		contest.getContestsBallots().add(cbs);

		ExportData exportData = new ExportData();
		List<Translatable> translations = exportData.getTranslations();

		translations.add(ballot);
		translations.add(contest);

		GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		List<TranslationExportResource> translationExportResources = classUnderTest.build(exportData);

		/* Verifications */
		Mockito.verify(mockGeneralSettingsService, Mockito.atLeastOnce()).getGeneralSettings();

		Map<String, FieldTranslationExportResource> texts = translationExportResources.get(0).getTexts();

		BallotFieldTranslationExportResource bfter = (BallotFieldTranslationExportResource) texts.get(ballot.getId());

		// TODO Alena add attributes?

		assertEquals(ballot.getTitle(), bfter.getTitle());
		assertEquals(ballot.getDescription(), bfter.getDescription());
	}

}
