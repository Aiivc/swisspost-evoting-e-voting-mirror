/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class BallotBoxTest.
 */
public class BallotBoxTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final BallotBox ballotBox1 = new BallotBox();
		final BallotBox ballotBox2 = ballotBox1;

		/* Execution */
		final boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("1");

		/* Execution */
		final boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");

		/* Execution */
		final boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final BallotBox ballotBox1 = new BallotBox();
		final BallotBox ballotBox2 = null;

		/* Execution */
		final boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("1");

		/* Execution */
		final boolean result = ballotBox1.hashCode() == ballotBox2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");

		/* Execution */
		final boolean result = ballotBox1.hashCode() == ballotBox2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
