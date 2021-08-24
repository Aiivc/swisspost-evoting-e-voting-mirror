/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.locale;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * The Class SupportedLocaleTest.
 */
public class SupportedLocaleTest {

	/**
	 * Test get default locale.
	 */
	@Test
	public void testGetDateAndTimeFormatHappyPath1() {
		assertEquals("dd/MM/yyyy HH:mm", SupportedLocale.getDateAndTimeFormatForLanguageTag("en-GB"));

	}

	/**
	 * Test get date format invalid1.
	 */
	@Test
	public void testGetDateAndTimeFormatInvalid1() {
		assertEquals(null, SupportedLocale.getDateAndTimeFormatForLanguageTag("invalid"));
	}

	/**
	 * Test get default locale.
	 */
	@Test
	public void testGetDefaultLocale() {
		assertEquals("en-GB", SupportedLocale.getDefaultLocale());
	}

	/**
	 * Test get date format for language tag happy path1.
	 */
	@Test
	public void testGetDateFormatForLanguageTagHappyPath1() {
		assertEquals("dd/MM/yyyy", SupportedLocale.getDateFormatForLanguageTag("en-GB"));

	}

	/**
	 * Test get date format for language tag invalid1.
	 */
	@Test
	public void testGetDateFormatForLanguageTagInvalid1() {
		assertEquals(null, SupportedLocale.getDateFormatForLanguageTag("invalid"));

	}

	/**
	 * Test get time format for language tag happy path1.
	 */
	@Test
	public void testGetTimeFormatForLanguageTagHappyPath1() {
		assertEquals("HH:mm", SupportedLocale.getTimeFormatForLanguageTag("en-GB"));

	}

	/**
	 * Test get time format for language tag invalid1.
	 */
	@Test
	public void testGetTimeFormatForLanguageTagInvalid1() {
		assertEquals(null, SupportedLocale.getTimeFormatForLanguageTag("invalid"));

	}
}
