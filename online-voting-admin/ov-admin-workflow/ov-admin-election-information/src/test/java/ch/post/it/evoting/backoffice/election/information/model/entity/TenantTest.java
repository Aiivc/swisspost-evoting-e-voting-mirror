/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class TenantTest.
 */
public class TenantTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		Tenant tenant1 = new Tenant();
		Tenant tenant2 = tenant1;

		/* Execution */
		boolean result = tenant1.equals(tenant2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		Tenant tenant1 = new Tenant();
		tenant1.setId("1");
		Tenant tenant2 = new Tenant();
		tenant2.setId("1");

		/* Execution */
		boolean result = tenant1.equals(tenant2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		Tenant tenant1 = new Tenant();
		tenant1.setId("1");
		Tenant tenant2 = new Tenant();
		tenant2.setId("2");

		/* Execution */
		boolean result = tenant1.equals(tenant2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		Tenant tenant1 = new Tenant();
		Tenant tenant2 = null;

		/* Execution */
		boolean result = tenant1.equals(tenant2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		Tenant tenant1 = new Tenant();
		tenant1.setId("1");
		Tenant tenant2 = new Tenant();
		tenant2.setId("1");

		/* Execution */
		boolean result = tenant1.hashCode() == tenant2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		Tenant tenant1 = new Tenant();
		tenant1.setId("1");
		Tenant tenant2 = new Tenant();
		tenant2.setId("2");

		/* Execution */
		boolean result = tenant1.hashCode() == tenant2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
