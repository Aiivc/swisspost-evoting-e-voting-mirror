/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
		Option option1 = new Option();
		Option option2 = option1;

		/* Execution */
		boolean result = option1.equals(option2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference same id.
	 */
	@Test
	public void testEqualsDifferentReferenceSameId() {

		/* Preparation */
		Option option1 = new Option();
		option1.setId("1");
		Option option2 = new Option();
		option2.setId("1");

		/* Execution */
		boolean result = option1.equals(option2);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test equals different reference different id.
	 */
	@Test
	public void testEqualsDifferentReferenceDifferentId() {

		/* Preparation */
		Option option1 = new Option();
		option1.setId("1");
		Option option2 = new Option();
		option2.setId("2");

		/* Execution */
		boolean result = option1.equals(option2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test equals to null.
	 */
	@Test
	public void testEqualsToNull() {

		/* Preparation */
		Option option1 = new Option();
		Option option2 = null;

		/* Execution */
		boolean result = option1.equals(option2);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test hash code different reference same id.
	 */
	@Test
	public void testHashCodeDifferentReferenceSameId() {

		/* Preparation */
		Option option1 = new Option();
		option1.setId("1");
		Option option2 = new Option();
		option2.setId("1");

		/* Execution */
		boolean result = option1.hashCode() == option2.hashCode();

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test hash code different reference different id.
	 */
	@Test
	public void testHashCodeDifferentReferenceDifferentId() {

		/* Preparation */
		Option option1 = new Option();
		option1.setId("1");
		Option option2 = new Option();
		option2.setId("2");

		/* Execution */
		boolean result = option1.hashCode() == option2.hashCode();

		/* Verification */
		assertFalse(result);
	}
}
