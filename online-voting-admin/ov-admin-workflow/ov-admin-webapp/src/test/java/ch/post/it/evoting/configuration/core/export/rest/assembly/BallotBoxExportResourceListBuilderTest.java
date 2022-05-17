/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.BallotBoxExportResource;

/**
 * The Class BallotBoxExportResourceListBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxExportResourceListBuilder classUnderTest = new BallotBoxExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;

	/**
	 * Test build.
	 *
	 * @throws ParseException
	 */
	@Test
	public void testBuild() throws ParseException {

		/* Preparation */

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("bbId");
		ballotBox.setTitle("title");
		ballotBox.setDescription("description");
		ballotBox.setAlias("alias");
		ballotBox.setStatus(Status.LOCKED);
		ballotBox.setTimeZone("+02:00");

		final DateFormat dateTimeFormat = new SimpleDateFormat(SupportedLocale.getDateAndTimeFormatForLanguageTag(Locale.UK.toLanguageTag()), Locale.UK);

		final Date fromDate = dateTimeFormat.parse("22/10/2015 00:00");
		final Date toDate = dateTimeFormat.parse("25/10/2015 01:00");

		ballotBox.setDateFrom(fromDate);
		ballotBox.setDateTo(toDate);
		ballotBox.setGracePeriod(4444);
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("eeId");
		ballotBox.setElectionEvent(ee);

		final List<BallotBox> administrationAuthorities = new ArrayList<BallotBox>();

		administrationAuthorities.add(ballotBox);

		final ExportData exportData = new ExportData();
		exportData.getBallotBoxes().add(ballotBox);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<BallotBoxExportResource> ballotBoxExportResources = classUnderTest.build(exportData);

		/* Verifications */
		final BallotBoxExportResource ballotBoxExportResource = ballotBoxExportResources.get(0);

		assertEquals("bbId", ballotBoxExportResource.getId());
		assertEquals("title", ballotBoxExportResource.getDefaultTitle());
		assertEquals("description", ballotBoxExportResource.getDefaultDescription());
		assertEquals("alias", ballotBoxExportResource.getAlias());
		assertEquals("21/10/2015 22:00", ballotBoxExportResource.getDateFrom());
		assertEquals("24/10/2015 23:00", ballotBoxExportResource.getDateTo());
	}
}
