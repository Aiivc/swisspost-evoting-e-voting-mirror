/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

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
@RunWith(MockitoJUnitRunner.class)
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
	 * Test build votation.
	 */
	@Test
	public void testBuildVotation() {

		/* Preparation */
		final Contest contest = new Contest();
		contest.setLanguageTag("en-GB");
		contest.setId("myID");
		contest.setTitle("title");
		contest.setDescription("description");
		contest.setStatus(Status.LOCKED);

		final Ballot ballot = new Ballot();
		ballot.setLanguageTag("en-GB");
		ballot.setId("bId");
		ballot.setTitle("title");
		ballot.setDescription("description");
		ballot.setStatus(Status.LOCKED);

		final ContestsBallotsId primaryKey = new ContestsBallotsId();
		primaryKey.setBallot(ballot);
		primaryKey.setContest(contest);

		final ContestsBallots cbs = new ContestsBallots();
		cbs.getPrimaryKey().setBallot(ballot);
		cbs.getPrimaryKey().setContest(contest);

		contest.getContestsBallots().add(cbs);

		final ExportData exportData = new ExportData();
		final List<Translatable> translations = exportData.getTranslations();

		translations.add(ballot);
		translations.add(contest);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<TranslationExportResource> translationExportResources = classUnderTest.build(exportData);

		/* Verifications */
		Mockito.verify(mockGeneralSettingsService, Mockito.atLeastOnce()).getGeneralSettings();

		final Map<String, FieldTranslationExportResource> texts = translationExportResources.get(0).getTexts();

		final BallotFieldTranslationExportResource bfter = (BallotFieldTranslationExportResource) texts.get(ballot.getId());

		// TODO Alena add attributes?

		assertEquals(ballot.getTitle(), bfter.getTitle());
		assertEquals(ballot.getDescription(), bfter.getDescription());
	}

}
