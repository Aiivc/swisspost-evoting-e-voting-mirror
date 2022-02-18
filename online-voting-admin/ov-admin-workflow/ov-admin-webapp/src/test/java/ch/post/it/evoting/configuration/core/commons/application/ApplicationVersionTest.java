/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import static org.junit.Assert.assertEquals;

import java.io.InputStream;
import java.util.Properties;

import javax.servlet.ServletContext;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * The Class ApplicationVersionTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ Properties.class, ApplicationVersion.class })
public class ApplicationVersionTest {

	/**
	 * The mock servlet context.
	 */
	@Mock
	private ServletContext mockServletContext;

	/**
	 * The mock in stream.
	 */
	@Mock
	private InputStream mockInStream;

	/**
	 * The mock properties.
	 */
	@Mock
	private Properties mockProperties;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		Whitebox.setInternalState(ApplicationVersion.class, "servletContext", mockServletContext);
	}

	/**
	 * Test get version happy path.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetVersionHappyPath() throws Exception {

		/* Expectation */
		Mockito.when(mockServletContext.getResourceAsStream("/META-INF/MANIFEST.MF")).thenReturn(mockInStream);

		PowerMockito.whenNew(Properties.class).withNoArguments().thenReturn(mockProperties);

		Mockito.when(mockProperties.get("Specification-Version")).thenReturn("version");

		/* Execution */
		final String version = ApplicationVersion.getVersion();

		/* Verification */
		Mockito.verify(mockServletContext).getResourceAsStream("/META-INF/MANIFEST.MF");

		PowerMockito.verifyNew(Properties.class).withNoArguments();

		Mockito.verify(mockProperties).load(mockInStream);

		Mockito.verify(mockProperties).get("Specification-Version");

		assertEquals("version", version);
	}
}
