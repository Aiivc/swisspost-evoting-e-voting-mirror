/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.login;

import java.io.BufferedReader;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.commons.application.ApplicationContextAwareCore;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * The Class CustomUsernamePasswordAuthenticationFilter.
 */
public class CustomUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

	/**
	 * The json username.
	 */
	private String jsonUsername;

	/**
	 * The json password.
	 */
	private String jsonPw;

	/**
	 * Obtain username.
	 *
	 * @param request the request
	 * @return the string
	 * @see org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter#obtainUsername(javax.servlet.http.HttpServletRequest)
	 */
	@Override
	protected String obtainUsername(final HttpServletRequest request) {
		return jsonUsername;
	}

	/**
	 * Obtain password.
	 *
	 * @param request the request
	 * @return the string
	 * @see org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter#obtainPassword(javax.servlet.http.HttpServletRequest)
	 */
	@Override
	protected String obtainPassword(final HttpServletRequest request) {
		return jsonPw;
	}

	/**
	 * Attempt authentication.
	 *
	 * @param request  the request
	 * @param response the response
	 * @return the authentication
	 * @see org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter#attemptAuthentication(javax.servlet.http.HttpServletRequest,
	 * javax.servlet.http.HttpServletResponse)
	 */
	@Override
	public Authentication attemptAuthentication(final HttpServletRequest request, final HttpServletResponse response) {

		LogUtil.info("Attempting authentication...");

		final String header = request.getHeader("Content-Type");

		if (header == null || !header.contains("application/json")) {
			LogUtil.info("Invalid Content-Type header: " + header);

			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return null;
		}

		final LoginRequest loginRequest = buildLoginRequest(request);
		jsonUsername = loginRequest.getUsername();
		jsonPw = loginRequest.getPassword();

		if (jsonUsername == null) {
			jsonUsername = "";
		}

		if (jsonPw == null) {
			jsonPw = "";
		}

		jsonUsername = jsonUsername.trim();

		if (isUsernameInvalidFormat(jsonUsername)) {
			throw new AuthenticationServiceException("Invalid characters in username");
		}

		final String transformedPassword = jsonPw;

		LogUtil.info("Candidate Username: " + jsonUsername);

		final UsernamePasswordAuthenticationToken authRequest;

		authRequest = validateAndPreparePwdEncryption(response, transformedPassword);

		if (authRequest == null) {
			throw new AuthenticationServiceException("Error in password descryption");
		}

		// Allow subclasses to set the "details" property
		setDetails(request, authRequest);

		return getAuthenticationManager().authenticate(authRequest);
	}

	/**
	 * Checks if is username invalid.
	 *
	 * @param userName the user name
	 * @return true, if is username invalid
	 */
	private boolean isUsernameInvalidFormat(final String userName) {

		final boolean invalid;

		final FieldStrictnessValidator fieldStrictnessValidator = (FieldStrictnessValidator) ApplicationContextAwareCore
				.getBean(FieldStrictnessValidator.class);

		invalid = fieldStrictnessValidator.fieldContainsIllegalCharacter(userName) || fieldStrictnessValidator
				.userNameHasNotCorrectCharacters(userName);

		return invalid;
	}

	/**
	 * Validate and prepare pwd encryption.
	 *
	 * @param response            the response
	 * @param transformedPassword the transformed password
	 * @return the username password authentication token
	 */
	private UsernamePasswordAuthenticationToken validateAndPreparePwdEncryption(final HttpServletResponse response, final String transformedPassword) {

		String pbkdf = transformedPassword;

		try {
			final PKBDFProxy pKBDFProxy = (PKBDFProxy) ApplicationContextAwareCore.getBean(PKBDFProxy.class);

			if (pKBDFProxy == null) {
				LogUtil.error("Cannot use cryprolib in password encrypion...");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				return null;
			}

			final UserService userService = (UserService) ApplicationContextAwareCore.getBean(UserService.class);

			if (userService == null) {
				LogUtil.error("Cannot get user service...");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				return null;
			}

			final User user = userService.findByUsername(jsonUsername);
			if (user == null) {
				LogUtil.error("Cannot find user...");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				return null;
			}

			pbkdf = pKBDFProxy.createPBKDF(jsonPw, user.getSalt());

		} catch (final GeneralCryptoLibException ex) {
			LogUtil.error(ex, "Cannot use cryprolib in password encrypion...");
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return null;
		}

		return new UsernamePasswordAuthenticationToken(jsonUsername, pbkdf);
	}

	/**
	 * Builds the login request.
	 *
	 * @param request the request
	 * @return the login request
	 */
	protected LoginRequest buildLoginRequest(final HttpServletRequest request) {

		LoginRequest loginRequest = null;

		try {
			final StringBuilder sb = new StringBuilder();
			String line;
			final BufferedReader reader = request.getReader();

			while ((line = reader.readLine()) != null) {
				sb.append(line);
			}

			// JSON transformation
			final ObjectMapper mapper = new ObjectMapper();

			loginRequest = mapper.readValue(sb.toString(), LoginRequest.class);

		} catch (final JsonParseException ex) {
			LogUtil.error(ex, "JsonParseException: " + ex.getMessage());
			throw new AuthenticationServiceException("JsonParseException: " + ex.getMessage());
		} catch (final JsonMappingException ex) {
			LogUtil.error(ex, "JsonParseException: " + ex.getMessage());
			throw new AuthenticationServiceException("JsonMappingException: " + ex.getMessage());
		} catch (final IOException ex) {
			LogUtil.error(ex, "IOException: " + ex.getMessage());
			throw new AuthenticationServiceException("IOException: " + ex.getMessage());
		}

		return loginRequest;
	}
}
