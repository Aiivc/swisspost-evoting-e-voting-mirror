/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.system.rest.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.configuration.core.commons.application.ApplicationVersion;
import ch.post.it.evoting.configuration.core.system.rest.resource.SystemInformationResource;

/**
 * The Class SystemInfoControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class SystemInfoControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final SystemInfoController classUnderTest = new SystemInfoController();

	/**
	 * Test get system version.
	 */
	@Test
	public void testGetSystemVersion() {

		/* Expectation */
		Mockito.mockStatic(ApplicationVersion.class);
		Mockito.when(ApplicationVersion.getVersion()).thenReturn("version");

		/* Execution */
		final ResponseEntity<SystemInformationResource> result = classUnderTest.getSystemVersion();

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("version", result.getBody().getSystemVersion());
	}
}
