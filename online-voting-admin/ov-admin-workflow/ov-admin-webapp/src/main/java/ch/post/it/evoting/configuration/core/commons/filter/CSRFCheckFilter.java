/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.filter;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.filter.OncePerRequestFilter;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class CSRFCheckFilter.
 */
public class CSRFCheckFilter extends OncePerRequestFilter {

	/**
	 * The Constant TOKEN_HEADER.
	 */
	private static final String TOKEN_HEADER = "X-CSRF-TOKEN";

	/**
	 * The Constant _401.
	 */
	private static final int _401 = 401;

	// Unfortunately this cannot be set via init-params because of a bug
	// combining filters DelegatingFilterProxy and GenericFilterBean
	private final String urlPatternExcludeRegex = ".*/api/export/tenants/.*";

	private Pattern urlPatternExclude = null;

	@Override
	protected void initFilterBean() throws ServletException {
		urlPatternExclude = Pattern.compile(urlPatternExcludeRegex);
		super.initFilterBean();
	}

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

		final String uri = request.getRequestURI();

		if (checkCSRFTokenToUrl(uri)) {
			final String csrfHeaderValue = request.getHeader(TOKEN_HEADER);

			if (csrfHeaderValue == null) {
				LogUtil.error("Requested URI: " + request.getRequestURI());
				LogUtil.error("Invalid CSRF token");
				response.sendError(_401);
				return;
			}

			if (!isTokenInSessionValid(request, response, csrfHeaderValue)) {
				return;
			}

		} else {
			LogUtil.info("URL excluded from CSRF verification: " + uri);
		}

		filterChain.doFilter(request, response);
	}

	/**
	 * Checks the URL against the regular expression to apply filter.
	 *
	 * @param url
	 * @return url is filtered
	 */
	private boolean checkCSRFTokenToUrl(final String url) {
		if (urlPatternExclude == null) {
			return true;
		}

		final Matcher m = urlPatternExclude.matcher(url);
		final boolean b = m.matches();
		return !b;
	}

	/**
	 * Checks if is token in session valid.
	 *
	 * @param request         the request
	 * @param response        the response
	 * @param csrfHeaderValue the csrf header value
	 * @return true, if is token in session valid
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	private boolean isTokenInSessionValid(final HttpServletRequest request, final HttpServletResponse response, final String csrfHeaderValue)
			throws IOException {

		final HttpSession session = request.getSession();
		final AuthorizationProfile authorizationProfile = (AuthorizationProfile) session.getAttribute("authorizationProfile");

		if (authorizationProfile == null) {
			LogUtil.error("No authorization profile found");
			response.sendError(_401);
			return false;
		}

		final String userToken = authorizationProfile.getToken();

		if (userToken == null) {
			LogUtil.error("No user token found in session");
			response.sendError(_401);
			return false;
		}

		if (!userToken.equals(csrfHeaderValue)) {
			LogUtil.error("User token is not the same with the requested one");
			response.sendError(_401);
			return false;
		}

		return true;
	}
}
