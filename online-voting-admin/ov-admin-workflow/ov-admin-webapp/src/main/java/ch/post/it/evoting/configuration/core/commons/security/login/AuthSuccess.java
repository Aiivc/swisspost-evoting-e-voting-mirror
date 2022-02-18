/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.login;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.application.ApplicationVersion;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.CSRFTokenGenerator;
import ch.post.it.evoting.configuration.core.commons.security.account.ConfigurationUserDetails;

/**
 * The Class AuthSuccess is responsible to set a http message on successful login.
 */
@Component
public class AuthSuccess extends SimpleUrlAuthenticationSuccessHandler {

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.security.web.authentication. SimpleUrlAuthenticationSuccessHandler
	 * #onAuthenticationSuccess(javax.servlet.http.HttpServletRequest,
	 * javax.servlet.http.HttpServletResponse, org.springframework.security.core.Authentication)
	 */
	@Override
	public void onAuthenticationSuccess(final HttpServletRequest request, final HttpServletResponse response, final Authentication authentication)
			throws IOException, ServletException {

		final Object principal = authentication.getPrincipal();

		if (!(principal instanceof ConfigurationUserDetails)) {

			LogUtil.error("principal is NOT instanceof ConfigurationUserDetails");

			throw new ServletException("principal is NOT instanceof ConfigurationUserDetails");
		}

		LogUtil.info(ActionOnResource.LOGIN, "OUTCOME=200" + "Authentication succeded.");

		final ConfigurationUserDetails userDetails = (ConfigurationUserDetails) principal;

		LogUtil.info("Building the authorization profile for username: " + userDetails.getUsername());

		final AuthorizationProfile authorizationProfile = buildAuthorizationProfile(userDetails);

		final HttpSession session = request.getSession();

		session.setAttribute("authorizationProfile", authorizationProfile);
		session.setAttribute("roles", authorizationProfile.getRole());

		final String systemVersion = ApplicationVersion.getVersion();
		session.setAttribute("systemVersion", systemVersion);

		final ObjectMapper objectMapper = new ObjectMapper();
		final String authorizationProfileString = objectMapper.writeValueAsString(authorizationProfile);

		response.setContentType("application/json; charset=UTF-8");
		final PrintWriter printout = response.getWriter();
		printout.print(authorizationProfileString);
		printout.flush();

		response.setStatus(HttpServletResponse.SC_OK);
	}

	/**
	 * Builds the authorization profile.
	 *
	 * @param userDetails the user details
	 * @return the authorization profile
	 */
	protected AuthorizationProfile buildAuthorizationProfile(final ConfigurationUserDetails userDetails) {

		// CSRF Token Generation
		final String token = CSRFTokenGenerator.generate();

		final AuthorizationProfile authorizationProfile = new AuthorizationProfile();
		authorizationProfile.setUsername(userDetails.getUsername());
		authorizationProfile.setFirstName(userDetails.getFirstName());
		authorizationProfile.setLastName(userDetails.getLastName());
		authorizationProfile.setToken(token);
		authorizationProfile.setRole(getRoles(userDetails));
		authorizationProfile.setEmail(userDetails.getEmail());

		return authorizationProfile;
	}

	/**
	 * Gets the roles.
	 *
	 * @param userDetails the user details
	 * @return the roles
	 */
	private String getRoles(final ConfigurationUserDetails userDetails) {

		final List<String> roles = new ArrayList<String>();

		for (final GrantedAuthority ga : userDetails.getAuthorities()) {
			roles.add(ga.getAuthority());
		}

		StringBuilder str = new StringBuilder();

		for (int i = 0; i < roles.size(); i++) {
			str = str.append(roles.get(i) + ",");
		}

		return str.substring(0, str.length() - 1);
	}
}
