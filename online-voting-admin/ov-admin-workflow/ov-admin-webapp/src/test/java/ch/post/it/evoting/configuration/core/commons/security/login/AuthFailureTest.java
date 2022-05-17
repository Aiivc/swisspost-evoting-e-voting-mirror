/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.login;

import static org.mockito.Mockito.verify;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.AuthenticationException;

/**
 * The Class AuthFailureTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AuthFailureTest {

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
	 * The mock exception.
	 */
	@Mock
	private AuthenticationException mockException;

	/**
	 * The mock session.
	 */
	@Mock
	private HttpSession mockSession;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private AuthFailure classUnderTest;

	/**
	 * Test on authentication failure.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testOnAuthenticationFailure() throws Exception {

		classUnderTest.onAuthenticationFailure(mockRequest, mockResponse, mockException);

		verify(mockResponse).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	}
}
