/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class SecurityWebAppInitializer tells Spring Security to set up the Spring Security filter chain for our servlet container on all the urls..
 */
public class SecurityWebAppInitializer extends AbstractSecurityWebApplicationInitializer {

	/**
	 * Instantiates a new security web app initializer.
	 */
	public SecurityWebAppInitializer() {
		super();
		LogUtil.info("Abstract Security Web Initializer...");
	}
}
