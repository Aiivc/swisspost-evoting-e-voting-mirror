/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class VotingCardSetTest.
 */
public class VotingCardSetTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final VotingCardSet votingCardSet1 = new VotingCardSet();
		final VotingCardSet votingCardSet2 = votingCardSet1;

		/* Execution */
		final boolean result = votingCardSet1.equals(votingCardSet2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final VotingCardSet votingCardSet1 = new VotingCardSet();
		votingCardSet1.setId("1");
		final VotingCardSet votingCardSet2 = new VotingCardSet();
		votingCardSet2.setId("1");

		/* Execution */
		final boolean result = votingCardSet1.equals(votingCardSet2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final VotingCardSet votingCardSet1 = new VotingCardSet();
		votingCardSet1.setId("1");
		final VotingCardSet votingCardSet2 = new VotingCardSet();
		votingCardSet2.setId("2");

		/* Execution */
		final boolean result = votingCardSet1.equals(votingCardSet2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final VotingCardSet votingCardSet1 = new VotingCardSet();
		final VotingCardSet votingCardSet2 = null;

		/* Execution */
		final boolean result = votingCardSet1.equals(votingCardSet2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final VotingCardSet votingCardSet1 = new VotingCardSet();
		votingCardSet1.setId("1");
		final VotingCardSet votingCardSet2 = new VotingCardSet();
		votingCardSet2.setId("1");

		/* Execution */
		final boolean result = votingCardSet1.hashCode() == votingCardSet2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final VotingCardSet votingCardSet1 = new VotingCardSet();
		votingCardSet1.setId("1");
		final VotingCardSet votingCardSet2 = new VotingCardSet();
		votingCardSet2.setId("2");

		/* Execution */
		final boolean result = votingCardSet1.hashCode() == votingCardSet2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
