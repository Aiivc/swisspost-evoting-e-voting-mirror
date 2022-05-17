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

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;

/**
 * The Class CSRFCheckFilterTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class CSRFCheckFilterTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private CSRFCheckFilter classUnderTest;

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

		/* Preparation */
		final StringBuffer requestedUrl = new StringBuffer();
		requestedUrl.append("requested_url");

		final AuthorizationProfile authorizationProfile = new AuthorizationProfile();
		authorizationProfile.setFirstName("Nikos");
		authorizationProfile.setToken("token_value");
		authorizationProfile.setUsername("admin");

		/* Expectations */
		Mockito.when(mockHttpServletRequest.getHeader("X-CSRF-TOKEN")).thenReturn("token_value");

		Mockito.when(mockHttpServletRequest.getSession()).thenReturn(mockHttpSession);

		Mockito.when(mockHttpServletRequest.getRequestURI()).thenReturn("/ov-configuration/api/generic/endpoint");

		Mockito.when(mockHttpSession.getAttribute("authorizationProfile")).thenReturn(authorizationProfile);

		/* Excecution */
		classUnderTest.doFilter(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getHeader("X-CSRF-TOKEN");

		Mockito.verify(mockHttpServletRequest).getSession();

		Mockito.verify(mockHttpSession).getAttribute("authorizationProfile");
	}

	/**
	 * Test do filter internal user token not match requested.
	 *
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 */
	@Test
	public void testDoFilterInternalUserTokenNotMatchRequested() throws ServletException, IOException {

		/* Preparation */
		final StringBuffer requestedUrl = new StringBuffer();
		requestedUrl.append("requested_url");

		final AuthorizationProfile authorizationProfile = new AuthorizationProfile();
		authorizationProfile.setFirstName("Nikos");
		authorizationProfile.setToken("token_value");
		authorizationProfile.setUsername("admin");

		/* Expectations */
		Mockito.when(mockHttpServletRequest.getHeader("X-CSRF-TOKEN")).thenReturn("another_token");

		Mockito.when(mockHttpServletRequest.getSession()).thenReturn(mockHttpSession);

		Mockito.when(mockHttpServletRequest.getRequestURI()).thenReturn("/ov-configuration/api/generic/endpoint");

		Mockito.when(mockHttpSession.getAttribute("authorizationProfile")).thenReturn(authorizationProfile);

		/* Excecution */
		classUnderTest.doFilter(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getHeader("X-CSRF-TOKEN");

		Mockito.verify(mockHttpServletRequest).getSession();

		Mockito.verify(mockHttpSession).getAttribute("authorizationProfile");
	}

	/**
	 * Test do filter internal null user token.
	 *
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 */
	@Test
	public void testDoFilterInternalNullUserToken() throws ServletException, IOException {

		/* Preparation */
		final StringBuffer requestedUrl = new StringBuffer();
		requestedUrl.append("requested_url");

		final AuthorizationProfile authorizationProfile = new AuthorizationProfile();
		authorizationProfile.setFirstName("Nikos");
		authorizationProfile.setToken(null);
		authorizationProfile.setUsername("admin");

		/* Expectations */
		Mockito.when(mockHttpServletRequest.getHeader("X-CSRF-TOKEN")).thenReturn("token_value");

		Mockito.when(mockHttpServletRequest.getSession()).thenReturn(mockHttpSession);

		Mockito.when(mockHttpServletRequest.getRequestURI()).thenReturn("/ov-configuration/api/generic/endpoint");

		Mockito.when(mockHttpSession.getAttribute("authorizationProfile")).thenReturn(authorizationProfile);

		/* Excecution */
		classUnderTest.doFilter(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getHeader("X-CSRF-TOKEN");

		Mockito.verify(mockHttpServletRequest).getSession();

		Mockito.verify(mockHttpSession).getAttribute("authorizationProfile");
	}

	/**
	 * Test do filter internal authorization profile null.
	 *
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 */
	@Test
	public void testDoFilterInternalAuthorizationProfileNull() throws ServletException, IOException {

		/* Preparation */
		final StringBuffer requestedUrl = new StringBuffer();
		requestedUrl.append("requested_url");

		final AuthorizationProfile authorizationProfile = null;

		/* Expectations */
		Mockito.when(mockHttpServletRequest.getHeader("X-CSRF-TOKEN")).thenReturn("token_value");

		Mockito.when(mockHttpServletRequest.getRequestURI()).thenReturn("/ov-configuration/api/generic/endpoint");

		Mockito.when(mockHttpServletRequest.getSession()).thenReturn(mockHttpSession);

		Mockito.when(mockHttpSession.getAttribute("authorizationProfile")).thenReturn(authorizationProfile);

		/* Excecution */
		classUnderTest.doFilter(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getHeader("X-CSRF-TOKEN");

		Mockito.verify(mockHttpServletRequest).getSession();

		Mockito.verify(mockHttpSession).getAttribute("authorizationProfile");
	}

	/**
	 * Test do filter internal csrf header value null.
	 *
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 */
	@Test
	public void testDoFilterInternalCsrfHeaderValueNull() throws ServletException, IOException {

		/* Preparation */
		final StringBuffer requestedUrl = new StringBuffer();
		requestedUrl.append("requested_url");

		final AuthorizationProfile authorizationProfile = new AuthorizationProfile();
		authorizationProfile.setFirstName("Nikos");
		authorizationProfile.setToken("token_value");
		authorizationProfile.setUsername("admin");

		/* Expectations */
		Mockito.when(mockHttpServletRequest.getHeader("X-CSRF-TOKEN")).thenReturn(null);

		Mockito.when(mockHttpServletRequest.getRequestURI()).thenReturn("/ov-configuration/api/generic/endpoint");

		/* Excecution */
		classUnderTest.doFilter(mockHttpServletRequest, mockHttpServletResponse, mockFilterChain);

		/* Verification */
		Mockito.verify(mockHttpServletRequest).getHeader("X-CSRF-TOKEN");
	}

}
