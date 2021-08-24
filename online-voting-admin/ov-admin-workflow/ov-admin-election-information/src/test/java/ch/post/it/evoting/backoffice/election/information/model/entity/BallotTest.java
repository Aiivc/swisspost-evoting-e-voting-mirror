/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
		Ballot ballot1 = new Ballot();
		Ballot ballot2 = ballot1;

		/* Execution */
		boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		Ballot ballot2 = new Ballot();
		ballot2.setId("1");

		/* Execution */
		boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		Ballot ballot2 = new Ballot();
		ballot2.setId("2");

		/* Execution */
		boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		Ballot ballot1 = new Ballot();
		Ballot ballot2 = null;

		/* Execution */
		boolean result = ballot1.equals(ballot2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		Ballot ballot2 = new Ballot();
		ballot2.setId("1");

		/* Execution */
		boolean result = ballot1.hashCode() == ballot2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		Ballot ballot2 = new Ballot();
		ballot2.setId("2");

		/* Execution */
		boolean result = ballot1.hashCode() == ballot2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
