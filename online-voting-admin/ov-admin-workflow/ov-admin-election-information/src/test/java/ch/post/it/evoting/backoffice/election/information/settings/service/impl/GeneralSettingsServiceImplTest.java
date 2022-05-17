/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.repository.GeneralSettingsRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Class GeneralSettingsServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class GeneralSettingsServiceImplTest {

	private static final String DEFAULT_WRITE_IN_ALPHABET = "I8Ohw6LDpsOgw6XDo8Okw6fDqcOqw6jDq8Otw67DrMOvw7HDs8O0w7LDuMO1w7bFk8O6w7vDucO8w7/DgcOCw4bDgMOFw4PDhMOHw4nDisOIw4vDjcONw4zDj8ORw5PDlMOYw5XDlsWSw5/DmsObw5nDnMW4QUJDREVGR0hJSktMTU7DkU9QUVJTw59UVVZXWFlaLWFiY2RlZmdoaWprbG1uw7FvcHFyc8OfdHV2d3h5eg==";

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final GeneralSettingsService classUnderTest = new GeneralSettingsServiceImpl();

	/**
	 * The mock general settings repository.
	 */
	@Mock
	private GeneralSettingsRepository mockGeneralSettingsRepository;

	/**
	 * Test get general settings.
	 */
	@Test
	public void testGetGeneralSettings() {

		/* Preparation */
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setId("0");
		generalSettings.setDefaultAuthTokenExpirationTime(0);
		generalSettings.setDefaultCertificatesValidityPeriod(1);
		generalSettings.setDefaultChallengeLength(2);
		generalSettings.setDefaultChallengeResponseExpirationTime(3);
		generalSettings.setDefaultMaximumNumberOfAttempts(4);
		generalSettings.setDefaultNumberVotesPerAuthToken(5);
		generalSettings.setDefaultNumberVotesPerVotingCard(6);
		generalSettings.setDefaultWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);
		generalSettings.setDefaultTranslationLocale("en-US");

		/* Expectations */
		Mockito.when(mockGeneralSettingsRepository.findById("0")).thenReturn(Optional.of(generalSettings));

		/* Execution */
		final GeneralSettingsData generalSettingsData = classUnderTest.getGeneralSettings();

		/* Verification */
		Mockito.verify(mockGeneralSettingsRepository).findById("0");
		assertNotNull(generalSettingsData);
		assertNotNull(generalSettingsData.getGeneralSettings());
		assertEquals("0", generalSettingsData.getGeneralSettings().getId());
	}

}
