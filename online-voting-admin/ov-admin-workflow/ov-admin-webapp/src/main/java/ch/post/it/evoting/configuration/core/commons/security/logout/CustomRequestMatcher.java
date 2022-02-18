/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.logout;

import javax.servlet.http.HttpServletRequest;

import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class CustomRequestMatcher.
 */
@Component
public class CustomRequestMatcher implements RequestMatcher {

	/**
	 * Matches.
	 *
	 * @param request the request
	 * @return true, if successful
	 * @see org.springframework.security.web.util.matcher.RequestMatcher#matches(javax.servlet.http.HttpServletRequest)
	 */
	@Override
	public boolean matches(final HttpServletRequest request) {
		final String str = request.getRequestURL().toString();

		if (str.contains("/login")) {
			LogUtil.info("Requesting authentication...");
			return true;
		} else {
			return false;
		}
	}
}
