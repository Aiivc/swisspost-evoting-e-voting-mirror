/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import static org.mockito.Mockito.verify;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.AuthenticationException;

public class EntryPointUnauthorizedHandlerTest {

	/**
	 * The mock request.
	 */
	@Mock
	private HttpServletRequest mockRequest;

	/**
	 * The mock response.
	 */
	@Mock
	private HttpServletResponse mockResponse;

	/**
	 * The mock authentication.
	 */
	@Mock
	private AuthenticationException mockAuthenticationException;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private EntryPointUnauthorizedHandler classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		classUnderTest = new EntryPointUnauthorizedHandler();
	}

	/**
	 * Test commence.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testCommence() throws Exception {

		classUnderTest.commence(mockRequest, mockResponse, mockAuthenticationException);

		verify(mockResponse).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Access Denied");
	}
}
