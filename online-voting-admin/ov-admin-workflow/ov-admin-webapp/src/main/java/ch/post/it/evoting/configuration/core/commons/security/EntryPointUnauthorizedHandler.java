/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class EntryPointUnauthorizedHandler is preventing the default behavior of Spring to show the login page which created.
 */
@Component
public class EntryPointUnauthorizedHandler implements AuthenticationEntryPoint {

	/**
	 * Commence.
	 *
	 * @param httpServletRequest  the http servlet request
	 * @param httpServletResponse the http servlet response
	 * @param e                   the e
	 * @throws IOException      Signals that an I/O exception has occurred.
	 * @throws ServletException the servlet exception
	 * @see org.springframework.security.web.AuthenticationEntryPoint #commence(javax.servlet.http.HttpServletRequest,
	 * javax.servlet.http.HttpServletResponse, org.springframework.security.core.AuthenticationException)
	 */
	@Override
	public void commence(final HttpServletRequest httpServletRequest, final HttpServletResponse httpServletResponse, final AuthenticationException e)
			throws IOException, ServletException {

		LogUtil.info("Access Denied");

		httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Access Denied");
	}
}
