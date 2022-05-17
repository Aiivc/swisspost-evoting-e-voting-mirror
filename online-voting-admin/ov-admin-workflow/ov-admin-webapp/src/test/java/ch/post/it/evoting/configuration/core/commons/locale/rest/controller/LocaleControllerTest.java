/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.locale.rest.controller;

import java.util.ArrayList;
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

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;

/**
 * The Class LocaleControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class LocaleControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final LocaleController classUnderTest = new LocaleController();

	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;

	/**
	 * Test get general settings happy path.
	 */
	@Test
	public void testGetGeneralSettingsHappyPath() {

		/* Preparation */
		List<Locale> locales = new ArrayList<Locale>();
		locales.add(Locale.UK);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentTranslationLocale()).thenReturn(Locale.UK);

		Mockito.when(mockLocaleService.getDefaultTranslationLocales()).thenReturn(locales);

		/* Execution */
		classUnderTest.getGeneralSettings();
	}
}
