/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ElectionEventTest.
 */
public class ElectionEventTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final ElectionEvent electionEvent1 = new ElectionEvent();
		final ElectionEvent electionEvent2 = electionEvent1;

		/* Execution */
		final boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		final ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("1");

		/* Execution */
		final boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		final ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");

		/* Execution */
		final boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final ElectionEvent electionEvent1 = new ElectionEvent();
		final ElectionEvent electionEvent2 = null;

		/* Execution */
		final boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		final ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("1");

		/* Execution */
		final boolean result = electionEvent1.hashCode() == electionEvent2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		final ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");

		/* Execution */
		final boolean result = electionEvent1.hashCode() == electionEvent2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
