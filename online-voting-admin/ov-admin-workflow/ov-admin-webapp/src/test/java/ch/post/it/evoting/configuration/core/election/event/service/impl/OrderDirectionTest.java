/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * The Class OrderDirectionTest.
 */
public class OrderDirectionTest {

	/**
	 * Test from string valid ascending.
	 */
	@Test
	public void testFromStringValidAscending() {
		assertNotNull(OrderDirection.fromString("asc"));
		assertEquals(OrderDirection.ASC, OrderDirection.fromString("asc"));
	}

	/**
	 * Test from string valid descending.
	 */
	@Test
	public void testFromStringValidDescending() {
		assertNotNull(OrderDirection.fromString("desc"));
		assertEquals(OrderDirection.DESC, OrderDirection.fromString("desc"));
	}

	/**
	 * Test from string invalid value.
	 */
	@Test
	public void testFromStringInvalidValue() {
		assertNull(OrderDirection.fromString("invalid"));
		assertEquals(null, OrderDirection.fromString("invalid"));
	}

	/**
	 * Test from string null value.
	 */
	@Test
	public void testFromStringNullValue() {
		assertNull(OrderDirection.fromString(null));
		assertEquals(null, OrderDirection.fromString(null));
	}

	/**
	 * Testget default ordering.
	 */
	@Test
	public void testgetDefaultOrdering() {
		assertEquals(OrderDirection.ASC, OrderDirection.getDefaultOrdering());
	}
}
