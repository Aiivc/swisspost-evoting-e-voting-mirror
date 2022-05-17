/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.healthCheck.service.impl;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.configuration.core.healthCheck.service.HealthCheckService;
import ch.post.it.evoting.configuration.model.repository.UserRepository;

/**
 * The Class HealthCheckServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class HealthCheckServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final HealthCheckService classUnderTest = new HealthCheckServiceImpl();

	/**
	 * The mock user repository.
	 */
	@Mock
	private UserRepository mockUserRepository;

	/**
	 * Test health check.
	 */
	@Test
	public void testHealthCheck() {
		classUnderTest.healthCheck();
	}

}
