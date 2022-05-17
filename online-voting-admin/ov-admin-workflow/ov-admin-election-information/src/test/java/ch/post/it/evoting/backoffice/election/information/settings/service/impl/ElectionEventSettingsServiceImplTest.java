/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventSettingsRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.ElectionEventSettingsService;

/**
 * The Class ElectionEventSettingsServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventSettingsServiceImplTest {

	private static final String DEFAULT_WRITE_IN_ALPHABET = "I8Ohw6LDpsOgw6XDo8Okw6fDqcOqw6jDq8Otw67DrMOvw7HDs8O0w7LDuMO1w7bFk8O6w7vDucO8w7/DgcOCw4bDgMOFw4PDhMOHw4nDisOIw4vDjcONw4zDj8ORw5PDlMOYw5XDlsWSw5/DmsObw5nDnMW4QUJDREVGR0hJSktMTU7DkU9QUVJTw59UVVZXWFlaLWFiY2RlZmdoaWprbG1uw7FvcHFyc8OfdHV2d3h5eg==";

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventSettingsService classUnderTest = new ElectionEventSettingsServiceImpl();

	/**
	 * The mock election event settings repository.
	 */
	@Mock
	private ElectionEventSettingsRepository mockElectionEventSettingsRepository;

	/**
	 * Test store election event settings happy path1.
	 */
	@Test
	public void testStoreElectionEventSettingsHappyPath1() {

		/* Preparation */
		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();
		electionEventSettings.setId("1");
		electionEventSettings.setAuthTokenExpirationTime(0);
		electionEventSettings.setCertificatesValidityPeriod(1);
		electionEventSettings.setChallengeLength(2);
		electionEventSettings.setChallengeResponseExpirationTime(3);
		electionEventSettings.setMaximumNumberOfAttempts(4);
		electionEventSettings.setNumberVotesPerAuthToken(5);
		electionEventSettings.setNumberVotesPerVotingCard(6);
		electionEventSettings.setWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);

		/* Expectations */
		Mockito.when(mockElectionEventSettingsRepository.save(electionEventSettings)).thenReturn(electionEventSettings);

		/* Execution */
		classUnderTest.storeElectionEventSettings(electionEventSettings);

		/* Verification */
		Mockito.verify(mockElectionEventSettingsRepository).save(electionEventSettings);
	}

	/**
	 * Test create from general settings happy path1.
	 */
	@Test
	public void testCreateFromGeneralSettingsHappyPath1() {
		/* Preparation */
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setId("1");
		generalSettings.setDefaultAuthTokenExpirationTime(0);
		generalSettings.setDefaultCertificatesValidityPeriod(1);
		generalSettings.setDefaultChallengeLength(2);
		generalSettings.setDefaultChallengeResponseExpirationTime(3);
		generalSettings.setDefaultMaximumNumberOfAttempts(4);
		generalSettings.setDefaultNumberVotesPerAuthToken(5);
		generalSettings.setDefaultNumberVotesPerVotingCard(6);
		generalSettings.setDefaultWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);
		generalSettings.setDefaultTranslationLocale("en-US");

		/* Execution */
		final ElectionEventSettings electionEventSettings = classUnderTest.createFromGeneralSettings(generalSettings);

		/* Verification */
		assertNotNull(electionEventSettings);
		assertEquals(new Integer(0), electionEventSettings.getAuthTokenExpirationTime());
		assertEquals(new Integer(1), electionEventSettings.getCertificatesValidityPeriod());
		assertEquals(new Integer(2), electionEventSettings.getChallengeLength());
		assertEquals(new Integer(3), electionEventSettings.getChallengeResponseExpirationTime());
		assertEquals(new Integer(4), electionEventSettings.getMaximumNumberOfAttempts());
		assertEquals(new Integer(5), electionEventSettings.getNumberVotesPerAuthToken());
		assertEquals(new Integer(6), electionEventSettings.getNumberVotesPerVotingCard());
		assertEquals(DEFAULT_WRITE_IN_ALPHABET, electionEventSettings.getWriteInAlphabet());

	}
}
