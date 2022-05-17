/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.commons.io.IOUtils;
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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.ElectionEventExportResource;

/**
 * The Class ElectionEventExportResourceListBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventExportResourceListBuilder classUnderTest = new ElectionEventExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;

	/**
	 * Test build.
	 *
	 * @throws ParseException
	 * @throws IOException
	 */
	@Test
	public void testBuild() throws ParseException, IOException {

		/* Preparation */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("myID");
		electionEvent.setTitle("title");
		electionEvent.setDescription("description");
		electionEvent.setAlias("alias");
		electionEvent.setStatus(Status.LOCKED);
		electionEvent.setTimeZone("+02:00");

		final DateFormat dateTimeFormat = new SimpleDateFormat(SupportedLocale.getDateAndTimeFormatForLanguageTag(Locale.UK.toLanguageTag()), Locale.UK);

		final Date fromDate = dateTimeFormat.parse("22/10/2015 00:00");
		final Date toDate = dateTimeFormat.parse("25/10/2015 01:00");

		electionEvent.setDateFrom(fromDate);
		electionEvent.setDateTo(toDate);

		final List<ElectionEvent> administrationAuthorities = new ArrayList<ElectionEvent>();

		administrationAuthorities.add(electionEvent);

		final byte[] representationsFileBytes = IOUtils.toByteArray(getClass().getClassLoader().getResourceAsStream("primes.csv"));
		final byte[] representationsSignatureFileBytes = IOUtils.toByteArray(getClass().getClassLoader().getResourceAsStream("primes.csv.p7"));
		final byte[] encryptionParametersFileBytes = IOUtils
				.toByteArray(getClass().getClassLoader().getResourceAsStream("encryptionParameters20191104192303176000000.json.sign"));

		final EncryptionParameters encryptionParameters = new EncryptionParameters();
		encryptionParameters.setRepresentationsFile(representationsFileBytes);
		encryptionParameters.setRepresentationsSignatureFile(representationsSignatureFileBytes);
		encryptionParameters.setEncryptionParametersFile(encryptionParametersFileBytes);
		electionEvent.setEncryptionParameters(encryptionParameters);

		final ExportData exportData = new ExportData();
		exportData.getElectionEvents().add(electionEvent);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<ElectionEventExportResource> electionEventExportResources = classUnderTest.build(exportData);

		/* Verifications */
		final ElectionEventExportResource electionEventExportResource = electionEventExportResources.get(0);

		assertEquals("myID", electionEventExportResource.getId());
		assertEquals("title", electionEventExportResource.getDefaultTitle());
		assertEquals("description", electionEventExportResource.getDefaultDescription());
		assertEquals("alias", electionEventExportResource.getAlias());
		assertEquals("21/10/2015 22:00", electionEventExportResource.getDateFrom());
		assertEquals("24/10/2015 23:00", electionEventExportResource.getDateTo());

		assertEquals(electionEventExportResource.getEncryptionParametersFile(), Base64.getEncoder().encodeToString(encryptionParametersFileBytes));
		assertEquals(electionEventExportResource.getRepresentationsSignatureFile(),
				Base64.getEncoder().encodeToString(representationsSignatureFileBytes));
		assertEquals(electionEventExportResource.getRepresentationsFile(), Base64.getEncoder().encodeToString(representationsFileBytes));
	}
}
