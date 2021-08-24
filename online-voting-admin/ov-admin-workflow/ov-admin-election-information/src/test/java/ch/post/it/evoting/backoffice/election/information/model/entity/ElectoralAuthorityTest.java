/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class ElectoralAuthorityTest.
 */
public class ElectoralAuthorityTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		ElectoralAuthority electoralAuthority1 = new ElectoralAuthority();
		ElectoralAuthority electoralAuthority2 = electoralAuthority1;

		/* Execution */
		boolean result = electoralAuthority1.equals(electoralAuthority2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		ElectoralAuthority electoralAuthority1 = new ElectoralAuthority();
		electoralAuthority1.setId("1");
		ElectoralAuthority electoralAuthority2 = new ElectoralAuthority();
		electoralAuthority2.setId("1");

		/* Execution */
		boolean result = electoralAuthority1.equals(electoralAuthority2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		ElectoralAuthority electoralAuthority1 = new ElectoralAuthority();
		electoralAuthority1.setId("1");
		ElectoralAuthority electoralAuthority2 = new ElectoralAuthority();
		electoralAuthority2.setId("2");

		/* Execution */
		boolean result = electoralAuthority1.equals(electoralAuthority2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		ElectoralAuthority electoralAuthority1 = new ElectoralAuthority();
		ElectoralAuthority electoralAuthority2 = null;

		/* Execution */
		boolean result = electoralAuthority1.equals(electoralAuthority2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		ElectoralAuthority electoralAuthority1 = new ElectoralAuthority();
		electoralAuthority1.setId("1");
		ElectoralAuthority electoralAuthority2 = new ElectoralAuthority();
		electoralAuthority2.setId("1");

		/* Execution */
		boolean result = electoralAuthority1.hashCode() == electoralAuthority2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		ElectoralAuthority electoralAuthority1 = new ElectoralAuthority();
		electoralAuthority1.setId("1");
		ElectoralAuthority electoralAuthority2 = new ElectoralAuthority();
		electoralAuthority2.setId("2");

		/* Execution */
		boolean result = electoralAuthority1.hashCode() == electoralAuthority2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
