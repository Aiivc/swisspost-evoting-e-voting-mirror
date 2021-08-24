/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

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
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test build.
	 *
	 * @throws ParseException
	 * @throws IOException
	 */
	@Test
	public void testBuild() throws ParseException, IOException {

		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("myID");
		electionEvent.setTitle("title");
		electionEvent.setDescription("description");
		electionEvent.setAlias("alias");
		electionEvent.setStatus(Status.LOCKED);
		electionEvent.setTimeZone("+02:00");

		DateFormat dateTimeFormat = new SimpleDateFormat(SupportedLocale.getDateAndTimeFormatForLanguageTag(Locale.UK.toLanguageTag()), Locale.UK);

		Date fromDate = dateTimeFormat.parse("22/10/2015 00:00");
		Date toDate = dateTimeFormat.parse("25/10/2015 01:00");

		electionEvent.setDateFrom(fromDate);
		electionEvent.setDateTo(toDate);

		List<ElectionEvent> administrationAuthorities = new ArrayList<ElectionEvent>();

		administrationAuthorities.add(electionEvent);

		byte[] representationsFileBytes = IOUtils.toByteArray(getClass().getClassLoader().getResourceAsStream("primes.csv"));
		byte[] representationsSignatureFileBytes = IOUtils.toByteArray(getClass().getClassLoader().getResourceAsStream("primes.csv.p7"));
		byte[] encryptionParametersFileBytes = IOUtils
				.toByteArray(getClass().getClassLoader().getResourceAsStream("encryptionParameters20191104192303176000000.json.sign"));

		EncryptionParameters encryptionParameters = new EncryptionParameters();
		encryptionParameters.setRepresentationsFile(representationsFileBytes);
		encryptionParameters.setRepresentationsSignatureFile(representationsSignatureFileBytes);
		encryptionParameters.setEncryptionParametersFile(encryptionParametersFileBytes);
		electionEvent.setEncryptionParameters(encryptionParameters);

		ExportData exportData = new ExportData();
		exportData.getElectionEvents().add(electionEvent);

		GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		List<ElectionEventExportResource> electionEventExportResources = classUnderTest.build(exportData);

		/* Verifications */
		ElectionEventExportResource electionEventExportResource = electionEventExportResources.get(0);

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
