/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.field.converter;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class StatusConverterTest.
 */
public class StatusConverterTest {

	/**
	 * The class under test.
	 */
	private StatusConverter classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new StatusConverter();
	}

	/**
	 * Test convert to database column.
	 */
	@Test
	public void testConvertToDatabaseColumn() {
		final Integer result = classUnderTest.convertToDatabaseColumn(Status.NEW);

		assertEquals(new Integer(1), result);
	}

	/**
	 * Test convert to entity attribute.
	 */
	@Test
	public void testConvertToEntityAttribute() {
		final Status result = classUnderTest.convertToEntityAttribute(new Integer(1));
		assertEquals(Status.NEW, result);
	}

	/**
	 * Test convert to database attribute exception.
	 */
	@Test(expected = IllegalArgumentException.class)
	public void testConvertToDatabaseAttributeException() {

		classUnderTest.convertToEntityAttribute(5);
	}
}
