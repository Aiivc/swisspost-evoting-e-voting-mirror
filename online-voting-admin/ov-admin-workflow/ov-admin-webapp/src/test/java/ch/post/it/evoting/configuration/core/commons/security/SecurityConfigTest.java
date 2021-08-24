/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.web.authentication.session.SessionFixationProtectionStrategy;

import ch.post.it.evoting.configuration.core.commons.security.account.UserDetailsServiceImpl;
import ch.post.it.evoting.configuration.core.commons.security.login.AuthFailure;
import ch.post.it.evoting.configuration.core.commons.security.login.AuthSuccess;
import ch.post.it.evoting.configuration.core.commons.security.login.CustomUsernamePasswordAuthenticationFilter;
import ch.post.it.evoting.configuration.core.commons.security.logout.CustomRequestMatcher;

/**
 * The Class SecurityConfigTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(SecurityConfig.class)
public class SecurityConfigTest {

	/**
	 * The mock builder.
	 */
	@Mock
	private AuthenticationManagerBuilder mockBuilder;

	/**
	 * The mock username password authentication filter.
	 */
	@Mock
	private CustomUsernamePasswordAuthenticationFilter mockUsernamePasswordAuthenticationFilter;

	/**
	 * The mock authentication manager.
	 */
	@Mock
	private AuthenticationManager mockAuthenticationManager;

	/**
	 * The mock auth failure.
	 */
	@Mock
	private AuthFailure mockAuthFailure;

	/**
	 * The mock auth success.
	 */
	@Mock
	private AuthSuccess mockAuthSuccess;

	/**
	 * The mock request matcher.
	 */
	@Mock
	private CustomRequestMatcher mockRequestMatcher;

	/**
	 * The mock session fixation protection strategy.
	 */
	@Mock
	private SessionFixationProtectionStrategy mockSessionFixationProtectionStrategy;

	/**
	 * The spy class under test.
	 */
	private SecurityConfig spyClassUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		spyClassUnderTest = PowerMockito.spy(new SecurityConfig());

		Whitebox.setInternalState(spyClassUnderTest, "authFailure", mockAuthFailure);
		Whitebox.setInternalState(spyClassUnderTest, "authSuccess", mockAuthSuccess);
		Whitebox.setInternalState(spyClassUnderTest, "requestMatcher", mockRequestMatcher);
		Whitebox.setInternalState(spyClassUnderTest, "sessionFixationProtectionStrategy", mockSessionFixationProtectionStrategy);
	}

	/**
	 * Test config auth builder.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testConfigAuthBuilder() throws Exception {

		spyClassUnderTest.configAuthBuilder(mockBuilder);

		verify(mockBuilder).userDetailsService(any(UserDetailsServiceImpl.class));
	}

	/**
	 * Test build username password authentication filter.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testBuildUsernamePasswordAuthenticationFilter() throws Exception {

		// Stubbing
		PowerMockito.whenNew(CustomUsernamePasswordAuthenticationFilter.class).withNoArguments().thenReturn(mockUsernamePasswordAuthenticationFilter);

		PowerMockito.doReturn(mockAuthenticationManager).when(spyClassUnderTest, "authenticationManager");

		// Executing
		spyClassUnderTest.buildUsernamePasswordAuthenticationFilter();

		// Verifying
		PowerMockito.verifyNew(CustomUsernamePasswordAuthenticationFilter.class).withNoArguments();

		PowerMockito.verifyPrivate(spyClassUnderTest).invoke("authenticationManager");

		verify(mockUsernamePasswordAuthenticationFilter).setAuthenticationSuccessHandler(mockAuthSuccess);
		verify(mockUsernamePasswordAuthenticationFilter).setAuthenticationFailureHandler(mockAuthFailure);
		verify(mockUsernamePasswordAuthenticationFilter).setUsernameParameter("username");
		verify(mockUsernamePasswordAuthenticationFilter).setPasswordParameter("password");
		verify(mockUsernamePasswordAuthenticationFilter).setSessionAuthenticationStrategy(mockSessionFixationProtectionStrategy);
		verify(mockUsernamePasswordAuthenticationFilter).setRequiresAuthenticationRequestMatcher(mockRequestMatcher);
	}
}
