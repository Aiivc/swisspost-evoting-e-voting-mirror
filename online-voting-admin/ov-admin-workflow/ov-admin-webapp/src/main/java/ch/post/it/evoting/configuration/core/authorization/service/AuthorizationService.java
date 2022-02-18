/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.service;

import javax.servlet.http.HttpServletRequest;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;

/**
 * The Interface AuthorizationService.
 */
public interface AuthorizationService {

	/**
	 * Gets the authorization profile.
	 *
	 * @param request the request
	 * @return the authorization profile
	 */
	AuthorizationProfile getAuthorizationProfile(HttpServletRequest request);

	/**
	 * Update authorization profile.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param request              the request
	 * @return the authorization profile
	 */
	AuthorizationProfile updateAuthorizationProfile(UpdateProfileRequest updateProfileRequest, HttpServletRequest request);

}
