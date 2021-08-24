/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
		ElectionEvent electionEvent1 = new ElectionEvent();
		ElectionEvent electionEvent2 = electionEvent1;

		/* Execution */
		boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("1");

		/* Execution */
		boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");

		/* Execution */
		boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		ElectionEvent electionEvent1 = new ElectionEvent();
		ElectionEvent electionEvent2 = null;

		/* Execution */
		boolean result = electionEvent1.equals(electionEvent2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("1");

		/* Execution */
		boolean result = electionEvent1.hashCode() == electionEvent2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");

		/* Execution */
		boolean result = electionEvent1.hashCode() == electionEvent2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
