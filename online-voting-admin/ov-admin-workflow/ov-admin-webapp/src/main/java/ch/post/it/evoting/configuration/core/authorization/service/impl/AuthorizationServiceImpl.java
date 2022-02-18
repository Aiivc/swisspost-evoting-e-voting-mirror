/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.service.impl;

import java.security.NoSuchAlgorithmException;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.authorization.service.AuthorizationService;
import ch.post.it.evoting.configuration.core.authorization.service.ProfileValidator;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * The Class AuthorizationServiceImpl.
 */
@Service
public class AuthorizationServiceImpl implements AuthorizationService {

	/**
	 * The Constant PROFILE.
	 */
	private static final String PROFILE = "Profile";

	/**
	 * The profile validator.
	 */
	@Autowired
	private ProfileValidator profileValidator;

	/**
	 * The user service.
	 */
	@Autowired
	private UserService userService;

	/**
	 * Gets the authorization profile.
	 *
	 * @param request the request
	 * @return the authorization profile
	 * @see ch.post.it.evoting.configuration.core.authorization.service. AuthorizationService#getAuthorizationProfile(javax.servlet.http.HttpServletRequest)
	 */
	@Override
	public AuthorizationProfile getAuthorizationProfile(final HttpServletRequest request) {

		LogUtil.info("Retrieving the authorization profile from the session...");

		final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()) {
			LogUtil.info("Not an authenticated user.");
			return null;
		}

		final HttpSession session = request.getSession(false);

		if (session == null) {
			LogUtil.info("Session is null");
			return null;
		}

		return (AuthorizationProfile) session.getAttribute("authorizationProfile");
	}

	/**
	 * Update authorization profile.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param request              the request
	 * @return the authorization profile
	 */
	@Override
	public AuthorizationProfile updateAuthorizationProfile(final UpdateProfileRequest updateProfileRequest, final HttpServletRequest request) {

		final CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()) {
			LogUtil.info("Not an authenticated user.");
			return null;
		}
		final HttpSession session = request.getSession(false);

		if (session == null) {
			LogUtil.info("Session is null");
			return null;
		}

		return updateUserAndBuildAuthorizationProfile(updateProfileRequest, errors, authentication, session);
	}

	/**
	 * Update user and build authorization profile.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param errors               the errors
	 * @param authentication       the authentication
	 * @param session              the session
	 * @return the authorization profile
	 */
	private AuthorizationProfile updateUserAndBuildAuthorizationProfile(final UpdateProfileRequest updateProfileRequest,
			final CustomAbstractBindingResult errors, final Authentication authentication, final HttpSession session) {

		AuthorizationProfile authorizationProfile = new AuthorizationProfile();

		try {
			profileValidator.validate(updateProfileRequest, errors);

			if (errors.hasFieldErrors()) {
				ErrorResults.buildResponseErrors(authorizationProfile.getErrors(), PROFILE, errors.getFieldErrors());
			} else {
				userService.updateUser(updateProfileRequest, authentication.getName());
				authorizationProfile = (AuthorizationProfile) session.getAttribute("authorizationProfile");
			}
		} catch (final NoSuchAlgorithmException | GeneralCryptoLibException e) {
			handleExceptions(e, authorizationProfile.getErrors());
		}

		return authorizationProfile;
	}

	/**
	 * Handle exceptions.
	 *
	 * @param e      the e
	 * @param errors the errors
	 */
	private void handleExceptions(final Exception e, final List<ResponseError> errors) {
		LogUtil.error(e, "Failed to update the user profile to voting portal");
		errors.add(ResponseError.createError(PROFILE, "N/A", "error.updating.user.profile.portal"));
	}

}
