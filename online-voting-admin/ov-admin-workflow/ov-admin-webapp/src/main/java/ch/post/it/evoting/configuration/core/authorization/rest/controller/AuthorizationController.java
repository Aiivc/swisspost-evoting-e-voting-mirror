/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.authorization.service.AuthorizationService;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class AuthorizationController.
 */
@Controller
@Api(value = "/profile")
public class AuthorizationController {

	/**
	 * The authorization service.
	 */
	@Autowired
	private AuthorizationService authorizationService;

	/**
	 * Gets the user profile.
	 *
	 * @param request the request
	 * @return the user profile
	 */
	@ApiOperation(value = "Gets the users profile", response = AuthorizationProfile.class)
	@RequestMapping(value = "/api/profile", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('BLOCKER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<AuthorizationProfile> getUserProfile(final HttpServletRequest request) {

		final AuthorizationProfile authorizationProfile = authorizationService.getAuthorizationProfile(request);

		if (authorizationProfile == null) {
			return new ResponseEntity<AuthorizationProfile>(HttpStatus.UNAUTHORIZED);
		} else {
			return new ResponseEntity<AuthorizationProfile>(authorizationProfile, HttpStatus.OK);
		}
	}

	/**
	 * Updates an user profile.
	 *
	 * @param updateProfileRequest - the request with the necessary information to be updated
	 * @param request              the request
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates the user profile", response = AuthorizationProfile.class)
	@RequestMapping(value = "/api/profile", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('PREACTIVE')")
	public ResponseEntity<AuthorizationProfile> updateUserProfile(final @RequestBody
			UpdateProfileRequest updateProfileRequest, final HttpServletRequest request) {

		HttpStatus httpStatus = HttpStatus.OK;

		final AuthorizationProfile authorizationProfile = authorizationService.updateAuthorizationProfile(updateProfileRequest, request);

		if (authorizationProfile == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		} else if (authorizationProfile.getErrors() != null && !authorizationProfile.getErrors().isEmpty()) {
			httpStatus = HttpStatus.BAD_REQUEST;
		}
		LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "updating user profile.");

		return new ResponseEntity<>(authorizationProfile, httpStatus);
	}

}
