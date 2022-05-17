/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Class VotingCardsContextUrlBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class VotingCardsContextUrlBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardsContextUrlBuilder classUnderTest = new VotingCardsContextUrlBuilder();

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;

	/**
	 * Test build voting cards basic data request url.
	 */
	@Test
	public void testBuildVotingCardsBasicDataRequestUrl() {

		/* Preparation */

		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setVoterMaterialContextUrl("http://vm");
		generalSettings.setVoterMaterialCredentialsPath("/informations");
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Expectation */

		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final String url = classUnderTest.getPathVoterMaterialVotes();

		/* Verification */

		Mockito.verify(mockGeneralSettingsService).getGeneralSettings();

		assertNotNull(url);
		assertEquals("http://vm/informations", url);
	}

	/**
	 * Test build voting cards status request url.
	 */
	@Test
	public void testBuildVotingCardsStatusRequestUrl() {

		/* Preparation */

		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setVotingWorkflowContextUrl("http://vw");
		generalSettings.setVotingWorkflowInformationsPath("/votes");
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Expectation */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final String url = classUnderTest.getPathVotingWorkflowVotes();

		/* Verification */

		Mockito.verify(mockGeneralSettingsService).getGeneralSettings();

		assertNotNull(url);
		assertEquals("http://vw/votes", url);
	}

	/**
	 * Test download inactive voting cards request url.
	 */
	@Test
	public void testDownloadInactiveVotingCardsRequestUrl() {

		/* Preparation */

		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setVotingWorkflowContextUrl("http://vw");
		generalSettings.setVotingWorkflowInformationsPath("/votes");
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Expectation */

		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final String url = classUnderTest.getPathVotingWorkflowVotes();

		/* Verification */
		Mockito.verify(mockGeneralSettingsService).getGeneralSettings();

		assertNotNull(url);
		assertEquals("http://vw/votes", url);
	}
}
