/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ElectionEventSettingsTest.
 */
public class ElectionEventSettingsTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		ElectionEventSettings electionEventSettings1 = new ElectionEventSettings();
		ElectionEventSettings electionEventSettings2 = electionEventSettings1;

		/* Execution */
		boolean result = electionEventSettings1.equals(electionEventSettings2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		ElectionEventSettings electionEventSettings1 = new ElectionEventSettings();
		electionEventSettings1.setId("1");
		ElectionEventSettings electionEventSettings2 = new ElectionEventSettings();
		electionEventSettings2.setId("1");

		/* Execution */
		boolean result = electionEventSettings1.equals(electionEventSettings2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEventSettings electionEventSettings1 = new ElectionEventSettings();
		electionEventSettings1.setId("1");
		ElectionEventSettings electionEventSettings2 = new ElectionEventSettings();
		electionEventSettings2.setId("2");

		/* Execution */
		boolean result = electionEventSettings1.equals(electionEventSettings2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		ElectionEventSettings electionEventSettings1 = new ElectionEventSettings();
		ElectionEventSettings electionEventSettings2 = null;

		/* Execution */
		boolean result = electionEventSettings1.equals(electionEventSettings2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		ElectionEventSettings electionEventSettings1 = new ElectionEventSettings();
		electionEventSettings1.setId("1");
		ElectionEventSettings electionEventSettings2 = new ElectionEventSettings();
		electionEventSettings2.setId("1");

		/* Execution */
		boolean result = electionEventSettings1.hashCode() == electionEventSettings2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEventSettings electionEventSettings1 = new ElectionEventSettings();
		electionEventSettings1.setId("1");
		ElectionEventSettings electionEventSettings2 = new ElectionEventSettings();
		electionEventSettings2.setId("2");

		/* Execution */
		boolean result = electionEventSettings1.hashCode() == electionEventSettings2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
