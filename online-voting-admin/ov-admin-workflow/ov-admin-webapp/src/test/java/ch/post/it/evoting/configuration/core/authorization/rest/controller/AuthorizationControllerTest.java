/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.controller;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.authorization.service.AuthorizationService;

/**
 * The Class AuthorizationControllerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(AuthorizationController.class)
public class AuthorizationControllerTest {

	/**
	 * The mock request.
	 */
	@Mock
	private HttpServletRequest mockRequest;

	/**
	 * The mock update profile request
	 */
	@Mock
	private UpdateProfileRequest mockUpdateProfileRequest;

	/**
	 * The mock authorization profile.
	 */
	@Mock
	private AuthorizationProfile mockAuthorizationProfile;

	/**
	 * The mock authorization service.
	 */
	@Mock
	private AuthorizationService mockAuthorizationService;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private AuthorizationController classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new AuthorizationController();
		MockitoAnnotations.initMocks(this);

	}

	/**
	 * Test get user profile ok.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetUserProfileOK() throws Exception {

		// stubbing
		when(mockAuthorizationService.getAuthorizationProfile(mockRequest)).thenReturn(mockAuthorizationProfile);

		PowerMockito.whenNew(ResponseEntity.class).withArguments(mockAuthorizationProfile, HttpStatus.OK).thenReturn(any(ResponseEntity.class));

		// executing
		classUnderTest.getUserProfile(mockRequest);

		// verifying
		PowerMockito.verifyNew(ResponseEntity.class).withArguments(mockAuthorizationProfile, HttpStatus.OK);
	}

	/**
	 * Test get user profile unauthorized.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetUserProfileUnauthorized() throws Exception {

		// stubbing
		when(mockAuthorizationService.getAuthorizationProfile(mockRequest)).thenReturn(null);

		PowerMockito.whenNew(ResponseEntity.class).withArguments(mockAuthorizationProfile, HttpStatus.OK).thenReturn(any(ResponseEntity.class));

		// executing
		classUnderTest.getUserProfile(mockRequest);

		// verifying
		PowerMockito.verifyNew(ResponseEntity.class).withArguments(HttpStatus.UNAUTHORIZED);
	}

	/**
	 * Test update profile with user not authorized
	 *
	 * @throws Exception
	 */
	@Test
	public void testUpdateUserProfileNotAuthorized() throws Exception {
		// stubbing
		when(mockAuthorizationService.updateAuthorizationProfile(mockUpdateProfileRequest, mockRequest)).thenReturn(null);

		PowerMockito.whenNew(ResponseEntity.class).withArguments(HttpStatus.OK).thenReturn(any(), any());
		classUnderTest.updateUserProfile(mockUpdateProfileRequest, mockRequest);

		// verifying
		PowerMockito.verifyNew(ResponseEntity.class).withArguments(HttpStatus.UNAUTHORIZED);

	}

	/**
	 * Test update user profile ok.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateUserProfileOK() throws Exception {

		// stubbing
		doReturn(mockAuthorizationProfile).when(mockAuthorizationService).updateAuthorizationProfile(mockUpdateProfileRequest, mockRequest);

		PowerMockito.whenNew(ResponseEntity.class).withArguments(mockAuthorizationProfile, HttpStatus.OK).thenReturn(any(), any());

		// executing
		classUnderTest.updateUserProfile(mockUpdateProfileRequest, mockRequest);

		// verifying
		PowerMockito.verifyNew(ResponseEntity.class).withArguments(mockAuthorizationProfile, HttpStatus.OK);
	}
}
