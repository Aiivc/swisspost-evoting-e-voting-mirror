/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class AttributeTest.
 */
public class AttributeTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		Attribute attribute1 = new Attribute();
		Attribute attribute2 = attribute1;

		/* Execution */
		boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		Attribute attribute2 = new Attribute();
		attribute2.setId("1");

		/* Execution */
		boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		Attribute attribute2 = new Attribute();
		attribute2.setId("2");

		/* Execution */
		boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		Attribute attribute1 = new Attribute();
		Attribute attribute2 = null;

		/* Execution */
		boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		Attribute attribute2 = new Attribute();
		attribute2.setId("1");

		/* Execution */
		boolean result = attribute1.hashCode() == attribute2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		Attribute attribute2 = new Attribute();
		attribute2.setId("2");

		/* Execution */
		boolean result = attribute1.hashCode() == attribute2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
