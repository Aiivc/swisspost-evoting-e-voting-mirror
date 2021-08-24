/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ContestTest.
 */
public class ContestTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		Contest contest1 = new Contest();
		Contest contest2 = contest1;

		/* Execution */
		boolean result = contest1.equals(contest2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("1");

		/* Execution */
		boolean result = contest1.equals(contest2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("2");

		/* Execution */
		boolean result = contest1.equals(contest2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		Contest contest1 = new Contest();
		Contest contest2 = null;

		/* Execution */
		boolean result = contest1.equals(contest2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("1");

		/* Execution */
		boolean result = contest1.hashCode() == contest2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("2");

		/* Execution */
		boolean result = contest1.hashCode() == contest2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
