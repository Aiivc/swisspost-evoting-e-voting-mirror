/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.logout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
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
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.security.core.Authentication;

/**
 * The Class CustomLogoutSuccessHandlerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(CustomLogoutSuccessHandler.class)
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
	 * The mock cookie.
	 */
	@Mock
	private Cookie mockCookie;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private CustomLogoutSuccessHandler classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		classUnderTest = new CustomLogoutSuccessHandler();
	}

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

		PowerMockito.whenNew(Cookie.class).withArguments(eq("JSESSIONID"), anyString()).thenReturn(mockCookie);

		try {
			classUnderTest.onLogoutSuccess(mockRequest, mockResponse, mockAuthentication);
		} catch (final ServletException e) {
			fail("A ServletException should not be thrown");
		}

		PowerMockito.verifyNew(Cookie.class).withArguments(eq("JSESSIONID"), anyString());
		verify(mockCookie).setPath("/ov-configuration/");
		verify(mockCookie).setHttpOnly(true);
		verify(mockCookie).setMaxAge(0);
		verify(mockResponse).addCookie(mockCookie);
		verify(mockResponse).setStatus(HttpServletResponse.SC_OK);
	}
}
