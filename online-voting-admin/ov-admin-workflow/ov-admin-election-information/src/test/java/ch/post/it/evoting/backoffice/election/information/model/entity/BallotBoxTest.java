/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
		BallotBox ballotBox1 = new BallotBox();
		BallotBox ballotBox2 = ballotBox1;

		/* Execution */
		boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("1");

		/* Execution */
		boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");

		/* Execution */
		boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		BallotBox ballotBox1 = new BallotBox();
		BallotBox ballotBox2 = null;

		/* Execution */
		boolean result = ballotBox1.equals(ballotBox2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("1");

		/* Execution */
		boolean result = ballotBox1.hashCode() == ballotBox2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");

		/* Execution */
		boolean result = ballotBox1.hashCode() == ballotBox2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
