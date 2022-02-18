/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import java.io.IOException;
import java.util.Properties;

import javax.servlet.ServletContext;

import org.springframework.web.context.ServletContextAware;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;

/**
 * The Class ApplicationVersion.
 */
public class ApplicationVersion implements ServletContextAware {

	/**
	 * The current version.
	 */
	private static String CURRENT_VERSION = null;

	/**
	 * The servlet context.
	 */
	private static ServletContext servletContext = null;

	/**
	 * Gets the version.
	 *
	 * @return the version
	 */
	public static String getVersion() {
		try {
			final String name = "/META-INF/MANIFEST.MF";
			final Properties props = new Properties();
			props.load(servletContext.getResourceAsStream(name));

			CURRENT_VERSION = (String) props.get("Specification-Version");
		} catch (final IOException e) {
			LogUtil.warn(e, "Error trying to get the version.");
			CURRENT_VERSION = "N/A";
		}

		return CURRENT_VERSION;
	}

	/**
	 * Inits the context.
	 *
	 * @param context the context
	 */
	private static void initContext(final ServletContext context) {
		servletContext = context;
	}

	/**
	 * Sets the servlet context.
	 *
	 * @param servletContext the new servlet context
	 * @see org.springframework.web.context.ServletContextAware#setServletContext(javax.servlet.ServletContext)
	 */
	public void setServletContext(final ServletContext servletContext) {
		initContext(servletContext);
	}

}
