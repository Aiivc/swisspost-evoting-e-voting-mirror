/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ElectoralBoardMemberTest.
 */
public class ElectoralBoardMemberTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		ElectoralBoardMember electoralBoardMember2 = electoralBoardMember1;

		/* Execution */
		boolean result = electoralBoardMember1.equals(electoralBoardMember2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		electoralBoardMember1.setId("1");
		ElectoralBoardMember electoralBoardMember2 = new ElectoralBoardMember();
		electoralBoardMember2.setId("1");

		/* Execution */
		boolean result = electoralBoardMember1.equals(electoralBoardMember2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		electoralBoardMember1.setId("1");
		ElectoralBoardMember electoralBoardMember2 = new ElectoralBoardMember();
		electoralBoardMember2.setId("2");

		/* Execution */
		boolean result = electoralBoardMember1.equals(electoralBoardMember2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		ElectoralBoardMember electoralBoardMember2 = null;

		/* Execution */
		boolean result = electoralBoardMember1.equals(electoralBoardMember2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		electoralBoardMember1.setId("1");
		ElectoralBoardMember electoralBoardMember2 = new ElectoralBoardMember();
		electoralBoardMember2.setId("1");

		/* Execution */
		boolean result = electoralBoardMember1.hashCode() == electoralBoardMember2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		ElectoralBoardMember electoralBoardMember1 = new ElectoralBoardMember();
		electoralBoardMember1.setId("1");
		ElectoralBoardMember electoralBoardMember2 = new ElectoralBoardMember();
		electoralBoardMember2.setId("2");

		/* Execution */
		boolean result = electoralBoardMember1.hashCode() == electoralBoardMember2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
