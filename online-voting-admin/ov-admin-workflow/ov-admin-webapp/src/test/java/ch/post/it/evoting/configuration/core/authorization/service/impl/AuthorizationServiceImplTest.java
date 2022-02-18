/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.service.impl;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.Whitebox;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.authorization.service.ProfileValidator;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class AuthorizationServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ SecurityContextHolder.class })
public class AuthorizationServiceImplTest {

	/**
	 * the profile validator service
	 */
	@Mock
	ProfileValidator profileValidatorMock;
	/**
	 * Error class for validations
	 */
	@Mock
	CustomAbstractBindingResult errors;
	/**
	 * Error class for validations
	 */
	@Mock
	CustomAbstractBindingResult errors2;
	/**
	 * The mock request.
	 */
	@Mock
	private HttpServletRequest mockRequest;
	/**
	 * The mock authentication.
	 */
	@Mock
	private Authentication mockAuthentication;
	/**
	 * The mock session.
	 */
	@Mock
	private HttpSession mockSession;
	/**
	 * The mock authorization profile.
	 */
	@Mock
	private AuthorizationProfile mockAuthorizationProfile;
	/**
	 * The mock security context.
	 */
	@Mock
	private SecurityContext mockSecurityContext;
	/**
	 * the update profile request
	 */
	@Mock
	private UpdateProfileRequest updateProfileRequestMock;
	/**
	 * the User service
	 */
	@Mock
	private UserService userServiceMock;
	/**
	 * The user entity
	 */
	@Mock
	private User userMock;
	/**
	 * The class under test.
	 */
	@InjectMocks
	private AuthorizationServiceImpl classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);

		classUnderTest = new AuthorizationServiceImpl();
		PowerMockito.mockStatic(SecurityContextHolder.class);
	}

	/**
	 * Test get authorization profile authenticated.
	 */
	@Test
	public void testGetAuthorizationProfileAuthenticated() {

		// stubbing
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockRequest.getSession(false)).thenReturn(mockSession);

		when(mockSession.getAttribute("authorizationProfile")).thenReturn(mockAuthorizationProfile);

		// executing
		classUnderTest.getAuthorizationProfile(mockRequest);

		// verifying
		verify(mockRequest).getSession(false);
		verify(mockSession).getAttribute("authorizationProfile");
	}

	/**
	 * Test get authorization profile not authenticated.
	 */
	@Test
	public void testGetAuthorizationProfileNotAuthenticated() {

		// stubbing
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(false);

		// executing
		final AuthorizationProfile authorizationProfile = classUnderTest.getAuthorizationProfile(mockRequest);

		// verifying
		assertNull(authorizationProfile);
	}

	/**
	 * Test get authorization profile null.
	 */
	@Test
	public void testGetAuthorizationProfileNull() {

		// stubbing
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(null);

		// executing
		final AuthorizationProfile authorizationProfile = classUnderTest.getAuthorizationProfile(mockRequest);

		// verifying
		assertNull(authorizationProfile);
	}

	/**
	 * Test get authorization profile null session.
	 */
	@Test
	public void testGetAuthorizationProfileNullSession() {

		// stubbing
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockRequest.getSession(false)).thenReturn(null);

		// executing
		final AuthorizationProfile authorizationProfile = classUnderTest.getAuthorizationProfile(mockRequest);

		// verifying
		assertNull(authorizationProfile);
	}

	/**
	 * Test update profile with null authorization context
	 */
	@Test
	public void testUpdateProfileNullAuthContext() {

		// stubbing
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);
		when(mockSecurityContext.getAuthentication()).thenReturn(null);

		final AuthorizationProfile authorizationProfile = classUnderTest.updateAuthorizationProfile(updateProfileRequestMock, mockRequest);

		assertNull(authorizationProfile);

	}

	/**
	 * Test update profile
	 */
	@Test
	public void testUpdateProfileOK() throws Exception {

		final String userId = "";
		final String mail = "email@scytl.com";

		// Expectations
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(errors);

		// stubbing
		Mockito.when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);
		Mockito.when(mockAuthentication.isAuthenticated()).thenReturn(true);
		Mockito.when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);
		Mockito.when(errors.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockAuthentication.getName()).thenReturn(userId);
		Mockito.when(userServiceMock.updateUser(updateProfileRequestMock, userId)).thenReturn(userMock);
		Mockito.when(mockRequest.getSession(false)).thenReturn(mockSession);
		Mockito.when(mockSession.getAttribute("authorizationProfile")).thenReturn(mockAuthorizationProfile);
		Mockito.when(mockAuthorizationProfile.getEmail()).thenReturn(mail);
		Whitebox.setInternalState(classUnderTest, "userService", userServiceMock);
		Whitebox.setInternalState(classUnderTest, "profileValidator", profileValidatorMock);

		final AuthorizationProfile authorizationProfile = classUnderTest.updateAuthorizationProfile(updateProfileRequestMock, mockRequest);

		// verifying
		Mockito.verify(userServiceMock).updateUser(updateProfileRequestMock, userId);
		assertNotNull(authorizationProfile.getEmail());
	}

}
