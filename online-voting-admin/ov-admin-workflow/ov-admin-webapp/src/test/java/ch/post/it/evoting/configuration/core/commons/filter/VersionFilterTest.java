/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * The Class VersionFilterTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class VersionFilterTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VersionFilter classUnderTest = new VersionFilter();

	/**
	 * The mock.
	 */
	@Mock
	private HttpServletRequest mockHttpServletRequest;

	/**
	 * The mock http servlet response.
	 */
	@Mock
	private HttpServletResponse mockHttpServletResponse;

	/**
	 * The mock filter chain.
	 */
	@Mock
	private FilterChain mockFilterChain;

	/**
	 * The mock http session.
	 */
	@Mock
	private HttpSession mockHttpSession;

	/**
	 * Test do filter internal happy path.
	 *
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 */
	@Test
	public void testDoFilterInternalHappyPath() throws ServletException, IOException {

		/* Expectation */
		Mockito.when(mockHttpServletRequest.getSession()).thenReturn(mockHttpSession);

		Mockito.when(mockHttpSession.getAttribute("systemVersion")).thenReturn("version");

		/* Execution */
		classUnderTest.doFilterInternal(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getSession();

		Mockito.verify(mockHttpSession).getAttribute("systemVersion");
	}

	/**
	 * Test do filter internal null version.
	 *
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 */
	@Test
	public void testDoFilterInternalNullVersion() throws ServletException, IOException {

		/* Expectation */
		Mockito.when(mockHttpServletRequest.getSession()).thenReturn(mockHttpSession);

		Mockito.when(mockHttpSession.getAttribute("systemVersion")).thenReturn(null);

		/* Execution */
		classUnderTest.doFilterInternal(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getSession();

		Mockito.verify(mockHttpSession).getAttribute("systemVersion");
	}
}
