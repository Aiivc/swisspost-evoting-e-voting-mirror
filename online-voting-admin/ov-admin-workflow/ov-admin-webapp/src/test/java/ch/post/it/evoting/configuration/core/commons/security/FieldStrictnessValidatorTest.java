/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The Class FieldStrictnessValidatorTest.
 */
public class FieldStrictnessValidatorTest {

	/**
	 * The class under test.
	 */
	private final FieldStrictnessValidator classUnderTest = new FieldStrictnessValidator();

	/**
	 * Test field contains change line happy path.
	 */
	@Test
	public void testFieldContainsIllegalCharacterTrue() {

		/* Preparation */
		String titleField = "Election \nEvent";

		/* Execution */
		boolean result = classUnderTest.fieldContainsIllegalCharacter(titleField);

		/* Verification */
		assertTrue(result);
	}

	/**
	 * Test field contains change line false.
	 */
	@Test
	public void testFieldContainsIllegalCharacterFalse() {

		/* Preparation */
		String titleField = "Election \\nEvent";

		/* Execution */
		boolean result = classUnderTest.fieldContainsIllegalCharacter(titleField);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test field contains change line with null.
	 */
	@Test
	public void testFieldContainsIllegalCharacterWithNull() {

		/* Execution */
		boolean result = classUnderTest.fieldContainsIllegalCharacter(null);

		/* Verification */
		assertFalse(result);
	}

	/**
	 * Test user name has not correct characters happy path.
	 */
	@Test
	public void testUserNameHasNotCorrectCharactersHappyPath() {

		/* Preparation */
		String username = "*";

		/* Execution */
		boolean contains = classUnderTest.userNameHasNotCorrectCharacters(username);

		/* Verification */
		assertTrue(contains);
	}
}
