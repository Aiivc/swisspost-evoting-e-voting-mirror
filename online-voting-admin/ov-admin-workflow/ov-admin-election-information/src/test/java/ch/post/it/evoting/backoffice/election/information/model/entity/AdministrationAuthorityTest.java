/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class AdministrationAuthorityTest.
 */
public class AdministrationAuthorityTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		final AdministrationAuthority administrationAuthority2 = administrationAuthority1;

		/* Execution */
		final boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		final AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("1");

		/* Execution */
		final boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		final AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("2");

		/* Execution */
		final boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		final AdministrationAuthority administrationAuthority2 = null;

		/* Execution */
		final boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		final AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("1");

		/* Execution */
		final boolean result = administrationAuthority1.hashCode() == administrationAuthority2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		final AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("2");

		/* Execution */
		final boolean result = administrationAuthority1.hashCode() == administrationAuthority2.hashCode();

		/* Verification */
		assertFalse(result);
	}

}
