/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.pagination;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * The Class ElectionEventOrderFieldTest.
 */
public class OrderFieldMapperTest {
	/**
	 * Test from string valid ascending.
	 */
	@Test
	public void testFromStringValidTitle() {
		assertNotNull(OrderFieldMapper.mapFromClientToBackend("title"));
		assertEquals("title", OrderFieldMapper.mapFromClientToBackend("title"));
	}

	/**
	 * Test from string valid descending.
	 */
	@Test
	public void testFromStringValidAlias() {
		assertNotNull(OrderFieldMapper.mapFromClientToBackend("alias"));
		assertEquals("alias", OrderFieldMapper.mapFromClientToBackend("alias"));
	}

	/**
	 * Test from string valid descending.
	 */
	@Test
	public void testFromStringValidDetails() {
		assertNotNull(OrderFieldMapper.mapFromClientToBackend("modificationDate"));
		assertEquals("lastModified", OrderFieldMapper.mapFromClientToBackend("modificationDate"));
	}

	/**
	 * Test from string valid status.
	 */
	@Test
	public void testFromStringValidStatus() {
		assertNotNull(OrderFieldMapper.mapFromClientToBackend("status"));
		assertEquals("status", OrderFieldMapper.mapFromClientToBackend("status"));
	}

	/**
	 * Test from string invalid value.
	 */
	@Test
	public void testFromStringInvalidValue() {
		assertNull(OrderFieldMapper.mapFromClientToBackend("invalid"));
		assertEquals(null, OrderFieldMapper.mapFromClientToBackend("invalid"));
	}

	/**
	 * Test from backend string null value.
	 */
	@Test
	public void testFromBackendStringNullValue() {
		assertNull(OrderFieldMapper.mapFromBackendToClient(null));
		assertEquals(null, OrderFieldMapper.mapFromBackendToClient(null));
	}

	/**
	 * Test from backend string valid title.
	 */
	@Test
	public void testFromBackendStringValidTitle() {
		assertNotNull(OrderFieldMapper.mapFromBackendToClient("title"));
		assertEquals("title", OrderFieldMapper.mapFromBackendToClient("title"));
	}

	/**
	 * Test from backend string valid alias.
	 */
	@Test
	public void testFromBackendStringValidAlias() {
		assertNotNull(OrderFieldMapper.mapFromBackendToClient("alias"));
		assertEquals("alias", OrderFieldMapper.mapFromBackendToClient("alias"));
	}

	/**
	 * Test from backend string valid details.
	 */
	@Test
	public void testFromBackendStringValidDetails() {
		assertNotNull(OrderFieldMapper.mapFromBackendToClient("lastModified"));
		assertEquals("modificationDate", OrderFieldMapper.mapFromBackendToClient("lastModified"));
	}

	/**
	 * Test from backend string valid status.
	 */
	@Test
	public void testFromBackendStringValidStatus() {
		assertNotNull(OrderFieldMapper.mapFromBackendToClient("status"));
		assertEquals("status", OrderFieldMapper.mapFromBackendToClient("status"));
	}

	/**
	 * Test from string invalid value.
	 */
	@Test
	public void testFromBackendStringInvalidValue() {
		assertNull(OrderFieldMapper.mapFromBackendToClient("invalid"));
		assertEquals(null, OrderFieldMapper.mapFromBackendToClient("invalid"));
	}

	/**
	 * Test from string null value.
	 */
	@Test
	public void testFromStringNullValue() {
		assertNull(OrderFieldMapper.mapFromBackendToClient(null));
		assertEquals(null, OrderFieldMapper.mapFromBackendToClient(null));
	}
}
