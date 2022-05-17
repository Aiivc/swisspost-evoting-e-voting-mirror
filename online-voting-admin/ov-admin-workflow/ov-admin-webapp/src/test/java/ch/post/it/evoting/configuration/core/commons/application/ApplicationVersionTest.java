/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Properties;

import javax.servlet.ServletContext;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * The Class ApplicationVersionTest.
 */
@RunWith(MockitoJUnitRunner.class)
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
	 * Setup.
	 */
	@Before
	public void setup() throws NoSuchFieldException, IllegalAccessException {
		final Field declaredField = ApplicationVersion.class.getDeclaredField("servletContext");
		declaredField.setAccessible(true);
		declaredField.set(null, mockServletContext);
	}

	/**
	 * Test get version happy path.
	 *
	 */
	@Test
	public void testGetVersionHappyPath() {

		/* Expectation */
		Mockito.when(mockServletContext.getResourceAsStream("/META-INF/MANIFEST.MF")).thenReturn(mockInStream);


		try (final MockedConstruction<Properties> ignored = Mockito.mockConstruction(Properties.class, this::prepareProperties)) {
			/* Execution */
			final String version = ApplicationVersion.getVersion();

			/* Verification */
			Mockito.verify(mockServletContext).getResourceAsStream("/META-INF/MANIFEST.MF");

			assertEquals("version", version);
		}

	}

	private void prepareProperties(Properties props, MockedConstruction.Context context) throws IOException {
		Mockito.when(props.get("Specification-Version")).thenReturn("version");
		Mockito.doCallRealMethod().when(props).load(Mockito.any(InputStream.class));
	}
}
