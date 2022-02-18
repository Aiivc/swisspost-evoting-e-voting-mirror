/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class OptionTest.
 */
public class OptionTest {

	/**
	 * Test equals same reference.
	 */
	@Test
	public void testEqualsSameReference() {

		/* Preparation */
		final Option option1 = new Option();
		final Option option2 = option1;

		/* Execution */
		final boolean result = option1.equals(option2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		final Option option1 = new Option();
		option1.setId("1");
		final Option option2 = new Option();
		option2.setId("1");

		/* Execution */
		final boolean result = option1.equals(option2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		final Option option1 = new Option();
		option1.setId("1");
		final Option option2 = new Option();
		option2.setId("2");

		/* Execution */
		final boolean result = option1.equals(option2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		final Option option1 = new Option();
		final Option option2 = null;

		/* Execution */
		final boolean result = option1.equals(option2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		final Option option1 = new Option();
		option1.setId("1");
		final Option option2 = new Option();
		option2.setId("1");

		/* Execution */
		final boolean result = option1.hashCode() == option2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		final Option option1 = new Option();
		option1.setId("1");
		final Option option2 = new Option();
		option2.setId("2");

		/* Execution */
		final boolean result = option1.hashCode() == option2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
