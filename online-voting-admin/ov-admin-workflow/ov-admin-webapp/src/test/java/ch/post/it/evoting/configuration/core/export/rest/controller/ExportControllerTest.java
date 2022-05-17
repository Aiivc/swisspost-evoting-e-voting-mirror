/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.controller;

import static org.junit.Assert.assertEquals;

import org.glassfish.jersey.internal.inject.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;
import org.glassfish.jersey.test.DeploymentContext;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.ServletDeploymentContext;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.glassfish.jersey.test.spi.TestContainerFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;
import ch.post.it.evoting.configuration.core.export.service.ExportProxy;

/**
 * The Class ExportControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ExportControllerTest extends JerseyTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ExportController classUnderTest = new ExportController();

	/**
	 * The mock export proxy.
	 */
	@Mock
	private ExportProxy mockExportProxy;

	/**
	 * Test get export of election events happy path.
	 */
	@Test
	public void testGetExportOfElectionEventsHappyPath() {

		/* Preparation */
		final SDMTenantExportResource sDMTenantExportResource = new SDMTenantExportResource();

		/* Expectation */
		Mockito.when(mockExportProxy.getExportOfElectionEvents("100")).thenReturn(sDMTenantExportResource);

		/* Execution */
		final ResponseEntity<?> result = classUnderTest.getExportOfElectionEvents("100");

		assertEquals(HttpStatus.OK, result.getStatusCode());

	}

	/**
	 * Test get export of election events null response.
	 */
	@Test
	public void testGetExportOfElectionEventsNullResponse() {

		/* Expectation */
		Mockito.when(mockExportProxy.getExportOfElectionEvents("100")).thenReturn(null);

		/* Execution */
		final ResponseEntity<?> result = classUnderTest.getExportOfElectionEvents("100");

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());

	}

	@Test
	public void testGetExportOfElectionEventsStatusIncluded() {

		// target("/ov-configuration/api/export/tenants/100").request().header("X-CSRF-TOKEN",
		// "4422a8eefe614497b6ad9d83e5d08bf9").get(String.class);

	}

	@Override
	protected TestContainerFactory getTestContainerFactory() {
		return new GrizzlyWebTestContainerFactory();
	}

	@Override
	protected DeploymentContext configureDeployment() {
		final ResourceConfig config = new ResourceConfig(ExportController.class).register(new AbstractBinder() {

			@Override
			protected void configure() {
				bind(LoggerFactory.getLogger("")).to(Logger.class);

			}
		});

		return ServletDeploymentContext.forServlet(new ServletContainer(config)).build();
	}

}
