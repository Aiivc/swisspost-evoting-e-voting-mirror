/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.logout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.Authentication;

/**
 * The Class CustomLogoutSuccessHandlerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomLogoutSuccessHandlerTest {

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
	private Authentication mockAuthentication;

	/**
	 * The mock session.
	 */
	@Mock
	private HttpSession mockSession;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private CustomLogoutSuccessHandler classUnderTest;

	/**
	 * Test on logout success session valid.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testOnLogoutSuccessSessionValid() throws Exception {

		when(mockRequest.getSession(false)).thenReturn(mockSession);

		try {
			classUnderTest.onLogoutSuccess(mockRequest, mockResponse, mockAuthentication);
			fail("Expected a ServletException to be thrown");
		} catch (final ServletException e) {
			assertEquals("Session is still valid.", e.getMessage());
		}
	}

	/**
	 * Test on logout success without session.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testOnLogoutSuccessWithoutSession() throws Exception {
		when(mockRequest.getSession(false)).thenReturn(null);

		try (final MockedConstruction<Cookie> cookieMockedConstruction = Mockito.mockConstruction(Cookie.class, ((mock, context) -> { }))) {
			classUnderTest.onLogoutSuccess(mockRequest, mockResponse, mockAuthentication);

			assertEquals(cookieMockedConstruction.constructed().size(), 1);
			final Cookie mockCookie = cookieMockedConstruction.constructed().get(0);
			verify(mockCookie).setPath("/ov-configuration/");
			verify(mockCookie).setHttpOnly(true);
			verify(mockCookie).setMaxAge(0);
			verify(mockResponse).addCookie(mockCookie);
			verify(mockResponse).setStatus(HttpServletResponse.SC_OK);
		} catch (final ServletException e) {
			fail("A ServletException should not be thrown");
		}
	}
}
