/*
 * (c) Copyright 2022 Swiss Post Ltd.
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
		final Contest contest1 = new Contest();
		final Contest contest2 = contest1;

		/* Execution */
		final boolean result = contest1.equals(contest2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final Contest contest1 = new Contest();
		contest1.setId("1");
		final Contest contest2 = new Contest();
		contest2.setId("1");

		/* Execution */
		final boolean result = contest1.equals(contest2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final Contest contest1 = new Contest();
		contest1.setId("1");
		final Contest contest2 = new Contest();
		contest2.setId("2");

		/* Execution */
		final boolean result = contest1.equals(contest2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final Contest contest1 = new Contest();
		final Contest contest2 = null;

		/* Execution */
		final boolean result = contest1.equals(contest2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final Contest contest1 = new Contest();
		contest1.setId("1");
		final Contest contest2 = new Contest();
		contest2.setId("1");

		/* Execution */
		final boolean result = contest1.hashCode() == contest2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final Contest contest1 = new Contest();
		contest1.setId("1");
		final Contest contest2 = new Contest();
		contest2.setId("2");

		/* Execution */
		final boolean result = contest1.hashCode() == contest2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
