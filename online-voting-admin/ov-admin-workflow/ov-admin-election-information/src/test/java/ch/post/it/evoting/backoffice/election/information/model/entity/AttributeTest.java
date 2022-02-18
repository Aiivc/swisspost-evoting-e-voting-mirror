/*
 * (c) Copyright 2022 Swiss Post Ltd.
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
		final Attribute attribute1 = new Attribute();
		final Attribute attribute2 = attribute1;

		/* Execution */
		final boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		final Attribute attribute2 = new Attribute();
		attribute2.setId("1");

		/* Execution */
		final boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		final Attribute attribute2 = new Attribute();
		attribute2.setId("2");

		/* Execution */
		final boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final Attribute attribute1 = new Attribute();
		final Attribute attribute2 = null;

		/* Execution */
		final boolean result = attribute1.equals(attribute2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		final Attribute attribute2 = new Attribute();
		attribute2.setId("1");

		/* Execution */
		final boolean result = attribute1.hashCode() == attribute2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final Attribute attribute1 = new Attribute();
		attribute1.setId("1");
		final Attribute attribute2 = new Attribute();
		attribute2.setId("2");

		/* Execution */
		final boolean result = attribute1.hashCode() == attribute2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
