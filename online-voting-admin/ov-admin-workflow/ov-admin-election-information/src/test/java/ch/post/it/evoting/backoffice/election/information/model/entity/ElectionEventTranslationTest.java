/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ElectionEventTranslationTest.
 */
public class ElectionEventTranslationTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		ElectionEventTranslation electionEventTranslation2 = electionEventTranslation1;

		/* Execution */
		boolean result = electionEventTranslation1.equals(electionEventTranslation2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		electionEventTranslation1.setId("1");
		ElectionEventTranslation electionEventTranslation2 = new ElectionEventTranslation();
		electionEventTranslation2.setId("1");

		/* Execution */
		boolean result = electionEventTranslation1.equals(electionEventTranslation2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		electionEventTranslation1.setId("1");
		ElectionEventTranslation electionEventTranslation2 = new ElectionEventTranslation();
		electionEventTranslation2.setId("2");

		/* Execution */
		boolean result = electionEventTranslation1.equals(electionEventTranslation2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		ElectionEventTranslation electionEventTranslation2 = null;

		/* Execution */
		boolean result = electionEventTranslation1.equals(electionEventTranslation2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		electionEventTranslation1.setId("1");
		ElectionEventTranslation electionEventTranslation2 = new ElectionEventTranslation();
		electionEventTranslation2.setId("1");

		/* Execution */
		boolean result = electionEventTranslation1.hashCode() == electionEventTranslation2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		electionEventTranslation1.setId("1");
		ElectionEventTranslation electionEventTranslation2 = new ElectionEventTranslation();
		electionEventTranslation2.setId("2");

		/* Execution */
		boolean result = electionEventTranslation1.hashCode() == electionEventTranslation2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
