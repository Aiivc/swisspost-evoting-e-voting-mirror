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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.EncryptionParametersExportResource;
import ch.post.it.evoting.configuration.core.export.rest.resource.SettingsExportResource;

/**
 * The Class SettingsExportResourceListBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class SettingsExportResourceListBuilderTest {

	private static final String DEFAULT_WRITE_IN_ALPHABET = "I8Ohw6LDpsOgw6XDo8Okw6fDqcOqw6jDq8Otw67DrMOvw7HDs8O0w7LDuMO1w7bFk8O6w7vDucO8w7/DgcOCw4bDgMOFw4PDhMOHw4nDisOIw4vDjcONw4zDj8ORw5PDlMOYw5XDlsWSw5/DmsObw5nDnMW4QUJDREVGR0hJSktMTU7DkU9QUVJTw59UVVZXWFlaLWFiY2RlZmdoaWprbG1uw7FvcHFyc8OfdHV2d3h5eg==";
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final SettingsExportResourceListBuilder classUnderTest = new SettingsExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;
	/**
	 * The encryption parameters export resource builder.
	 */
	@Mock
	private EncryptionParametersExportResourceBuilder encryptionParametersExportResourceBuilder;

	/**
	 * Test build.
	 */
	@Test
	public void testBuild() {

		/* Preparation */
		final ElectionEventSettings settings = new ElectionEventSettings();
		settings.setId("myID");
		settings.setAuthTokenExpirationTime(124);
		settings.setCertificatesValidityPeriod(300);
		settings.setChallengeLength(53421);
		settings.setChallengeResponseExpirationTime(72475);
		settings.setMaximumNumberOfAttempts(598734);
		settings.setNumberVotesPerAuthToken(83564);
		settings.setNumberVotesPerVotingCard(98745);
		settings.setWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("eeId");
		ee.setElectionEventSettings(settings);

		final List<ElectionEventSettings> settingss = new ArrayList<ElectionEventSettings>();

		settingss.add(settings);

		final ExportData exportData = new ExportData();
		exportData.getElectionEvents().add(ee);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		final EncryptionParametersExportResource encryptionParametersExportResource = new EncryptionParametersExportResource();

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(encryptionParametersExportResourceBuilder.build(ee)).thenReturn(encryptionParametersExportResource);

		/* Execution */
		final List<SettingsExportResource> settingsExportResources = classUnderTest.build(exportData);

		/* Verifications */
		Mockito.verify(mockGeneralSettingsService, Mockito.times(2)).getGeneralSettings();

		Mockito.verify(encryptionParametersExportResourceBuilder).build(ee);

		final SettingsExportResource settingsExportResource = settingsExportResources.get(0);

		assertEquals(Integer.valueOf(124), settingsExportResource.getAuthTokenExpirationTime());
		assertEquals(Integer.valueOf(300), settingsExportResource.getCertificatesValidityPeriod());
		assertEquals(Integer.valueOf(53421), settingsExportResource.getChallengeLength());
		assertEquals(Integer.valueOf(72475), settingsExportResource.getChallengeResponseExpirationTime());
		assertEquals(Integer.valueOf(598734), settingsExportResource.getMaximumNumberOfAttempts());
		assertEquals(Integer.valueOf(83564), settingsExportResource.getNumberVotesPerAuthToken());
		assertEquals(Integer.valueOf(98745), settingsExportResource.getNumberVotesPerVotingCard());
		assertEquals(Integer.valueOf(98745), settingsExportResource.getNumberVotesPerVotingCard());
		assertEquals(DEFAULT_WRITE_IN_ALPHABET, settingsExportResource.getWriteInAlphabet());
	}

}
