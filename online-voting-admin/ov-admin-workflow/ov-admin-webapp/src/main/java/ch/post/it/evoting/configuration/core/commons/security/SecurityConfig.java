/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.session.SessionFixationProtectionStrategy;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.account.UserDetailsServiceImpl;
import ch.post.it.evoting.configuration.core.commons.security.login.AuthFailure;
import ch.post.it.evoting.configuration.core.commons.security.login.AuthSuccess;
import ch.post.it.evoting.configuration.core.commons.security.login.CustomUsernamePasswordAuthenticationFilter;
import ch.post.it.evoting.configuration.core.commons.security.logout.CustomLogoutSuccessHandler;
import ch.post.it.evoting.configuration.core.commons.security.logout.CustomRequestMatcher;

/**
 * The Class SecurityConfig.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

	/**
	 * The auth failure.
	 */
	@Autowired
	private AuthFailure authFailure;

	/**
	 * The auth success.
	 */
	@Autowired
	private AuthSuccess authSuccess;

	/**
	 * The unauthorized handler.
	 */
	@Autowired
	private EntryPointUnauthorizedHandler unauthorizedHandler;

	/**
	 * The user details service.
	 */
	@Autowired
	private UserDetailsServiceImpl userDetailsService;

	/**
	 * The logout success handler.
	 */
	@Autowired
	private CustomLogoutSuccessHandler logoutSuccessHandler;

	/**
	 * The request matcher.
	 */
	@Autowired
	private CustomRequestMatcher requestMatcher;

	/**
	 * The session fixation protection strategy.
	 */
	@Autowired
	private SessionFixationProtectionStrategy sessionFixationProtectionStrategy;

	/**
	 * Configure the authentication manager builder.
	 *
	 * @param builder the builder
	 * @throws Exception the exception
	 */
	@Autowired
	public void configAuthBuilder(final AuthenticationManagerBuilder builder) throws Exception {
		builder.userDetailsService(userDetailsService);
	}

	/**
	 * Configures the access logic of the system urls.
	 *
	 * @param http is the object which is used to set the access logic
	 * @throws Exception the exception
	 */
	@Override
	protected void configure(final HttpSecurity http) throws Exception {

		LogUtil.info("Security Configuration started...");

		http.csrf().disable().formLogin().and().logout().logoutSuccessHandler(logoutSuccessHandler).and().authorizeRequests().antMatchers("/**")
				.permitAll().and().exceptionHandling().authenticationEntryPoint(unauthorizedHandler);

		http.addFilter(buildUsernamePasswordAuthenticationFilter());
	}

	/**
	 * Builds the username password authentication filter.
	 *
	 * @return the custom username password authentication filter
	 * @throws Exception the exception
	 */
	protected CustomUsernamePasswordAuthenticationFilter buildUsernamePasswordAuthenticationFilter() throws Exception {

		final CustomUsernamePasswordAuthenticationFilter usernamePasswordAuthenticationFilter = new CustomUsernamePasswordAuthenticationFilter();

		usernamePasswordAuthenticationFilter.setAuthenticationManager(authenticationManager());
		usernamePasswordAuthenticationFilter.setAuthenticationSuccessHandler(authSuccess);
		usernamePasswordAuthenticationFilter.setAuthenticationFailureHandler(authFailure);
		usernamePasswordAuthenticationFilter.setUsernameParameter("username");
		usernamePasswordAuthenticationFilter.setPasswordParameter("password");

		// Invokes applySessionFixation(HttpServletRequest) of class
		// SessionFixationProtectionStrategy which recreates the session
		usernamePasswordAuthenticationFilter.setSessionAuthenticationStrategy(sessionFixationProtectionStrategy);

		// The setFilterProcessesUrl(String) is deprecated, so we are using the
		// suggested setRequiresAuthenticationRequestMatcher(RequestMatcher)
		usernamePasswordAuthenticationFilter.setRequiresAuthenticationRequestMatcher(requestMatcher);

		return usernamePasswordAuthenticationFilter;
	}
}
