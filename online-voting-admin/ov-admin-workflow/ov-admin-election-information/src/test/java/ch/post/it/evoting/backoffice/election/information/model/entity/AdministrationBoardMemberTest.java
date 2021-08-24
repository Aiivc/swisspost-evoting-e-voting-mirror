/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class AdministrationBoardMemberTest.
 */
public class AdministrationBoardMemberTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		AdministrationBoardMember administrationBoardMember2 = administrationBoardMember1;

		/* Execution */
		boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("1");

		/* Execution */
		boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("2");

		/* Execution */
		boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		AdministrationBoardMember administrationBoardMember2 = null;

		/* Execution */
		boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("1");

		/* Execution */
		boolean result = administrationBoardMember1.hashCode() == administrationBoardMember2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("2");

		/* Execution */
		boolean result = administrationBoardMember1.hashCode() == administrationBoardMember2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
