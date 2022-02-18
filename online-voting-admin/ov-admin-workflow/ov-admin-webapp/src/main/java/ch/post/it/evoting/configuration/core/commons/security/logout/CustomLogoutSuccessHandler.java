/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.logout;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class CustomLogoutSuccessHandler.
 */
@Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.security.web.authentication.logout.LogoutSuccessHandler
	 * #onLogoutSuccess(javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpServletResponse,
	 * org.springframework.security.core.Authentication)
	 */
	@Override
	public void onLogoutSuccess(final HttpServletRequest request, final HttpServletResponse response, final Authentication authentication)
			throws IOException, ServletException {

		// Assuring that the current session has been invalidated.
		final HttpSession session = request.getSession(false);

		if (session == null) {
			LogUtil.info("Session is invalidated.");
		} else {
			throw new ServletException("Session is still valid.");
		}

		// Delete the invalidated "JSESSIONID" cookie from the browser
		final Cookie cookie = new Cookie("JSESSIONID", null);
		cookie.setPath("/ov-configuration/");
		cookie.setHttpOnly(true);
		cookie.setMaxAge(0);
		cookie.setSecure(true);
		response.addCookie(cookie);

		LogUtil.info("The cookie of this application with name JSESSIONID is deleted.");

		response.setStatus(HttpServletResponse.SC_OK);

		LogUtil.info(ActionOnResource.LOGOUT, "Log out succeded.");
	}
}
