/*
 * (c) Copyright 2022 Swiss Post Ltd.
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
		final AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		final AdministrationBoardMember administrationBoardMember2 = administrationBoardMember1;

		/* Execution */
		final boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		final AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("1");

		/* Execution */
		final boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		final AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("2");

		/* Execution */
		final boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		final AdministrationBoardMember administrationBoardMember2 = null;

		/* Execution */
		final boolean result = administrationBoardMember1.equals(administrationBoardMember2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		final AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("1");

		/* Execution */
		final boolean result = administrationBoardMember1.hashCode() == administrationBoardMember2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final AdministrationBoardMember administrationBoardMember1 = new AdministrationBoardMember();
		administrationBoardMember1.setId("1");
		final AdministrationBoardMember administrationBoardMember2 = new AdministrationBoardMember();
		administrationBoardMember2.setId("2");

		/* Execution */
		final boolean result = administrationBoardMember1.hashCode() == administrationBoardMember2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
