/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

/**
 * The Class VersionFilter.
 */
public class VersionFilter extends OncePerRequestFilter {

	/**
	 * The Constant ADMIN_PORTAL_VERSION.
	 */
	private static final String ADMIN_PORTAL_VERSION = "ADMIN-PORTAL-VERSION";

	/**
	 * Do filter internal.
	 *
	 * @param request     the request
	 * @param response    the response
	 * @param filterChain the filter chain
	 * @throws ServletException the servlet exception
	 * @throws IOException      Signals that an I/O exception has occurred.
	 * @see org.springframework.web.filter.OncePerRequestFilter#doFilterInternal(javax.servlet.http.HttpServletRequest,
	 * javax.servlet.http.HttpServletResponse, javax.servlet.FilterChain)
	 */
	@Override
	protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain)
			throws ServletException, IOException {

		final String systemVersion = (String) request.getSession().getAttribute("systemVersion");

		if (systemVersion == null) {
			response.addHeader(ADMIN_PORTAL_VERSION, "N/A");
		} else {
			response.addHeader(ADMIN_PORTAL_VERSION, systemVersion);
		}

		filterChain.doFilter(request, response);
	}

}
