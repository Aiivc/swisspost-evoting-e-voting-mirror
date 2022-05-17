/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.configuration.core.commons.locale.rest.resource.ContentLocaleSettingsResource;

/**
 * The Class ElectionEventTranslationServiceTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventTranslationServiceTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventTranslationService classUnderTest = new ElectionEventTranslationService();

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;

	/**
	 * Test get contest locale settings happy path.
	 */
	@Test
	public void testGetContentLocaleSettingsHappyPath() {

		/* Preparation */
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();
		electionEventSettings.setSupportedTranslationLocales("en-GB");
		electionEvent.setElectionEventSettings(electionEventSettings);
		electionEventData.getElectionEvents().add(electionEvent);

		/* Expectation */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockLocaleService.getCurrentTranslationLocale()).thenReturn(Locale.UK);

		/* Execution */
		final ContentLocaleSettingsResource result = classUnderTest.getContentLocaleSettings("1");

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("1");
		Mockito.verify(mockLocaleService, Mockito.atLeast(2)).getCurrentTranslationLocale();

		assertNotNull(result);
		assertEquals("ElectionEvent", result.getResourceType());
		assertEquals("en-GB", result.getDefaultContentLocale());

	}

	/**
	 * Test get contest locale settings worng ee id.
	 */
	@Test
	public void testGetContentLocaleSettingsWorngEEId() {

		/* Preparation */
		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectation */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);
		/* Execution */
		final ContentLocaleSettingsResource result = classUnderTest.getContentLocaleSettings("1");

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("1");

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());

	}

	/**
	 * Test get contest locale settings no election event locales.
	 */
	@Test
	public void testGetContentLocaleSettingsNoElectionEventLocales() {
		/* Preparation */
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();
		electionEvent.setElectionEventSettings(electionEventSettings);
		electionEventData.getElectionEvents().add(electionEvent);

		/* Expectation */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		/* Execution */
		final ContentLocaleSettingsResource result = classUnderTest.getContentLocaleSettings("1");

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("1");

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
	}
}
