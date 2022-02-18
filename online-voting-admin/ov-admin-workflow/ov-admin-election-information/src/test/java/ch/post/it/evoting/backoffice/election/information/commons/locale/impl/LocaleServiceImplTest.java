/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.locale.impl;

import static org.junit.Assert.assertEquals;

import java.util.Locale;

import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Class LocaleServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class LocaleServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final LocaleService classUnderTest = new LocaleServiceImpl();

	/**
	 * The mocked http session.
	 */
	@Mock
	private HttpSession mockedHttpSession;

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
	 * Test get current locale happy path1.
	 */
	@Test
	public void testGetCurrentUserLocaleHappyPath1() {

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("userLocaleTag")).thenReturn("en-GB");

		/* Execution */
		final Locale result = classUnderTest.getCurrentUserLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("userLocaleTag");
	}

	/**
	 * Test get current translation locale happy path1.
	 */
	@Test
	public void testGetCurrentTranslationLocaleHappyPath1() {

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("translationLocaleTag")).thenReturn("en-GB");

		/* Execution */
		final Locale result = classUnderTest.getCurrentTranslationLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("translationLocaleTag");
	}

	/**
	 * Test get current translation locale happy path1.
	 */
	@Test
	public void testGetCurrentTranslationLocaleHappyPath1NotSupported() {

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("translationLocaleTag")).thenReturn("en-US");

		/* Execution */
		final Locale result = classUnderTest.getCurrentTranslationLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("translationLocaleTag");
	}

	/**
	 * Test get current user locale happy path1 not supported.
	 */
	@Test
	public void testGetCurrentUserLocaleHappyPath1NotSupported() {

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("userLocaleTag")).thenReturn("en-US");

		/* Execution */
		final Locale result = classUnderTest.getCurrentUserLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("userLocaleTag");
	}

	/**
	 * Test get current locale session not set.
	 */
	@Test
	public void testGetCurrentUserLocaleSessionNotSet() {

		/* Preparation */
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setDefaultTranslationLocale("en-GB");
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("userLocaleTag")).thenReturn(null);

		/* Execution */
		final Locale result = classUnderTest.getCurrentUserLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("userLocaleTag");
	}

	/**
	 * Test get current translation locale session not set.
	 */
	@Test
	public void testGetCurrentTranslationLocaleSessionNotSet() {

		/* Preparation */
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setDefaultTranslationLocale("en-GB");
		generalSettingsData.setGeneralSettings(generalSettings);

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("translationLocaleTag")).thenReturn(null);

		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final Locale result = classUnderTest.getCurrentTranslationLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("translationLocaleTag");

		Mockito.verify(mockGeneralSettingsService).getGeneralSettings();

	}

	/**
	 * Test get default locale happy path1.
	 */
	@Test
	public void testGetDefaultLocaleHappyPath1() {

		/* Expectations */
		Mockito.when(mockedHttpSession.getAttribute("translationLocaleTag")).thenReturn("en-GB");

		/* Execution */
		final Locale result = classUnderTest.getCurrentUserLocale();
		assertEquals(Locale.UK, result);

		/* Verify */
		Mockito.verify(mockedHttpSession, Mockito.atLeastOnce()).getAttribute("userLocaleTag");
	}

	/**
	 * Test is valid date string valid.
	 */
	@Test
	public void testIsValidEnGBDateStringValid() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013 13:13", "en-GB");
		assertEquals(true, result);
	}

	/**
	 * Test is valid fr ch date string valid.
	 */
	@Test
	public void testIsValidFrCHDateStringValid() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013 13:13", "fr-CH");
		assertEquals(true, result);
	}

	/**
	 * Test is valid date string invalid.
	 */
	@Test
	public void testIsValidEnGBDateStringInvalid1() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013", "en-GB");
		assertEquals(false, result);
	}

	/**
	 * Test is valid date string invalid2.
	 */
	@Test
	public void testIsValidEnGBDateStringInvalid2() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12", "en-GB");
		assertEquals(false, result);
	}

	/**
	 * Test is valid date string invalid3.
	 */
	@Test
	public void testIsValidEnGBDateStringInvalid3() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013 12", "en-GB");
		assertEquals(false, result);
	}

	/**
	 * Test is valid en gb date string invalid4.
	 */
	@Test
	public void testIsValidEnGBDateStringInvalid4() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013 12:12", "xxxx");
		assertEquals(false, result);
	}

	/**
	 * Test is valid date string invalid.
	 */
	@Test
	public void testIsValidFrCHDateStringInvalid1() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013", "fr-CH");
		assertEquals(false, result);
	}

	/**
	 * Test is valid date string invalid2.
	 */
	@Test
	public void testIsValidFrCHDateStringInvalid2() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12", "fr-CH");
		assertEquals(false, result);
	}

	/**
	 * Test is valid date string invalid3.
	 */
	@Test
	public void testIsValidFrCHDateStringInvalid3() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013 12", "fr-CH");
		assertEquals(false, result);
	}

	/**
	 * Test is valid fr ch date string invalid4.
	 */
	@Test
	public void testIsValidFrCHDateStringInvalid4() {
		/* Execution */
		final boolean result = classUnderTest.isValidDateString("31/12/2013 12:12", "xxxx");
		assertEquals(false, result);
	}
}
