/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * The Class ElectionEventSelectableFieldTest.
 */
public class ElectionEventSelectableFieldTest {

	/**
	 * Test get by field name happy path test1.
	 */
	@Test
	public void testGetByFieldNameHappyPathTest1() {
		assertNotNull(ElectionEventSelectableField.getByFieldName("id"));
	}

	/**
	 * Test get by field name error field test1.
	 */
	@Test
	public void testGetByFieldNameErrorFieldTest1() {
		assertNull(ElectionEventSelectableField.getByFieldName("errorField"));
	}

}
