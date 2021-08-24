/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ElectionEventCountersTest.
 */
public class ElectionEventCountersTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		ElectionEventCounters electionEventCounters1 = new ElectionEventCounters();
		ElectionEventCounters electionEventCounters2 = electionEventCounters1;

		/* Execution */
		boolean result = electionEventCounters1.equals(electionEventCounters2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		ElectionEventCounters electionEventCounters1 = new ElectionEventCounters();
		electionEventCounters1.setId("1");
		ElectionEventCounters electionEventCounters2 = new ElectionEventCounters();
		electionEventCounters2.setId("1");

		/* Execution */
		boolean result = electionEventCounters1.equals(electionEventCounters2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEventCounters electionEventCounters1 = new ElectionEventCounters();
		electionEventCounters1.setId("1");
		ElectionEventCounters electionEventCounters2 = new ElectionEventCounters();
		electionEventCounters2.setId("2");

		/* Execution */
		boolean result = electionEventCounters1.equals(electionEventCounters2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		ElectionEventCounters electionEventCounters1 = new ElectionEventCounters();
		ElectionEventCounters electionEventCounters2 = null;

		/* Execution */
		boolean result = electionEventCounters1.equals(electionEventCounters2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		ElectionEventCounters electionEventCounters1 = new ElectionEventCounters();
		electionEventCounters1.setId("1");
		ElectionEventCounters electionEventCounters2 = new ElectionEventCounters();
		electionEventCounters2.setId("1");

		/* Execution */
		boolean result = electionEventCounters1.hashCode() == electionEventCounters2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		ElectionEventCounters electionEventCounters1 = new ElectionEventCounters();
		electionEventCounters1.setId("1");
		ElectionEventCounters electionEventCounters2 = new ElectionEventCounters();
		electionEventCounters2.setId("2");

		/* Execution */
		boolean result = electionEventCounters1.hashCode() == electionEventCounters2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
