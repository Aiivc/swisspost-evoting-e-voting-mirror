/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.healthCheck.rest.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.configuration.core.healthCheck.service.HealthCheckService;

/**
 * The Class HealthCheckControllerTest.
 */
public class HealthCheckControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private HealthCheckController classUnderTest;

	/**
	 * The mock health check service.
	 */
	@Mock
	private HealthCheckService mockHealthCheckService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test health check good.
	 */
	@Test
	public void testHealthCheckGood() {

		// Execution
		final ResponseEntity<String> responseEntity = classUnderTest.healthCheck();

		// Verifications
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("OK", responseEntity.getBody());
	}
}
