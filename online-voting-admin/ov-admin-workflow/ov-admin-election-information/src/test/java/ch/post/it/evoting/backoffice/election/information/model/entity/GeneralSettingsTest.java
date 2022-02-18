/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class GeneralSettingsTest.
 */
public class GeneralSettingsTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final GeneralSettings generalSettings1 = new GeneralSettings();
		final GeneralSettings generalSettings2 = generalSettings1;

		/* Execution */
		final boolean result = generalSettings1.equals(generalSettings2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final GeneralSettings generalSettings1 = new GeneralSettings();
		generalSettings1.setId("1");
		final GeneralSettings generalSettings2 = new GeneralSettings();
		generalSettings2.setId("1");

		/* Execution */
		final boolean result = generalSettings1.equals(generalSettings2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final GeneralSettings generalSettings1 = new GeneralSettings();
		generalSettings1.setId("1");
		final GeneralSettings generalSettings2 = new GeneralSettings();
		generalSettings2.setId("2");

		/* Execution */
		final boolean result = generalSettings1.equals(generalSettings2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final GeneralSettings generalSettings1 = new GeneralSettings();
		final GeneralSettings generalSettings2 = null;

		/* Execution */
		final boolean result = generalSettings1.equals(generalSettings2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final GeneralSettings generalSettings1 = new GeneralSettings();
		generalSettings1.setId("1");
		final GeneralSettings generalSettings2 = new GeneralSettings();
		generalSettings2.setId("1");

		/* Execution */
		final boolean result = generalSettings1.hashCode() == generalSettings2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final GeneralSettings generalSettings1 = new GeneralSettings();
		generalSettings1.setId("1");
		final GeneralSettings generalSettings2 = new GeneralSettings();
		generalSettings2.setId("2");

		/* Execution */
		final boolean result = generalSettings1.hashCode() == generalSettings2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
