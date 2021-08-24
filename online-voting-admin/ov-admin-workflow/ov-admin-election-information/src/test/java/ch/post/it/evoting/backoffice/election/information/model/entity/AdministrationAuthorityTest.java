/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
		AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		AdministrationAuthority administrationAuthority2 = administrationAuthority1;

		/* Execution */
		boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("1");

		/* Execution */
		boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("2");

		/* Execution */
		boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		AdministrationAuthority administrationAuthority2 = null;

		/* Execution */
		boolean result = administrationAuthority1.equals(administrationAuthority2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("1");

		/* Execution */
		boolean result = administrationAuthority1.hashCode() == administrationAuthority2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		AdministrationAuthority administrationAuthority1 = new AdministrationAuthority();
		administrationAuthority1.setId("1");
		AdministrationAuthority administrationAuthority2 = new AdministrationAuthority();
		administrationAuthority2.setId("2");

		/* Execution */
		boolean result = administrationAuthority1.hashCode() == administrationAuthority2.hashCode();

		/* Verification */
		assertFalse(result);
	}

}
