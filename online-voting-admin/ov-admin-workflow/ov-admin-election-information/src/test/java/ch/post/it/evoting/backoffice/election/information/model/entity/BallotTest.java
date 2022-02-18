/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class BallotTest.
 */
public class BallotTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final Ballot ballot1 = new Ballot();
		final Ballot ballot2 = ballot1;

		/* Execution */
		final boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		final Ballot ballot2 = new Ballot();
		ballot2.setId("1");

		/* Execution */
		final boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		final Ballot ballot2 = new Ballot();
		ballot2.setId("2");

		/* Execution */
		final boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final Ballot ballot1 = new Ballot();
		final Ballot ballot2 = null;

		/* Execution */
		final boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		final Ballot ballot2 = new Ballot();
		ballot2.setId("1");

		/* Execution */
		final boolean result = ballot1.hashCode() == ballot2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		final Ballot ballot2 = new Ballot();
		ballot2.setId("2");

		/* Execution */
		final boolean result = ballot1.hashCode() == ballot2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
