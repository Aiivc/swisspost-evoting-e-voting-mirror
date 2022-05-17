/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.hamcrest.MatcherAssert;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.session.SessionFixationProtectionStrategy;

import ch.post.it.evoting.configuration.core.commons.security.account.UserDetailsServiceImpl;
import ch.post.it.evoting.configuration.core.commons.security.login.AuthFailure;
import ch.post.it.evoting.configuration.core.commons.security.login.AuthSuccess;
import ch.post.it.evoting.configuration.core.commons.security.login.CustomUsernamePasswordAuthenticationFilter;
import ch.post.it.evoting.configuration.core.commons.security.logout.CustomRequestMatcher;

/**
 * The Class SecurityConfigTest.
 */
@RunWith(MockitoJUnitRunner.class)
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

	@Mock
	private AuthenticationConfiguration mockAuthenticationConfiguration;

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

	@Mock
	private UserDetailsServiceImpl userDetailsService;

	/**
	 * The spy class under test.
	 */
	@InjectMocks
	@Spy
	private SecurityConfig spyClassUnderTest = new SecurityConfig();

	/**
	 * Test config auth builder.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testConfigAuthBuilder() throws Exception {
		spyClassUnderTest.configAuthBuilder(mockBuilder);

		verify(mockBuilder).userDetailsService(userDetailsService);
	}

	/**
	 * Test build username password authentication filter.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testBuildUsernamePasswordAuthenticationFilter() throws Exception {

		// Stubbing
		Mockito.when(mockAuthenticationConfiguration.getAuthenticationManager()).thenReturn(mockAuthenticationManager);

		try (final MockedConstruction<CustomUsernamePasswordAuthenticationFilter> mockedConstruction = Mockito.mockConstruction(CustomUsernamePasswordAuthenticationFilter.class)) {
			// Executing
			spyClassUnderTest.buildUsernamePasswordAuthenticationFilter();

			// Verifying
			verify(mockAuthenticationConfiguration, times(1)).getAuthenticationManager();
			Assert.assertEquals(mockedConstruction.constructed().size(), 1);
			final CustomUsernamePasswordAuthenticationFilter filter = mockedConstruction.constructed().get(0);

			verify(filter).setAuthenticationSuccessHandler(mockAuthSuccess);
			verify(filter).setAuthenticationFailureHandler(mockAuthFailure);
			verify(filter).setUsernameParameter("username");
			verify(filter).setPasswordParameter("password");
			verify(filter).setSessionAuthenticationStrategy(mockSessionFixationProtectionStrategy);
			verify(filter).setRequiresAuthenticationRequestMatcher(mockRequestMatcher);
		}


	}

}
