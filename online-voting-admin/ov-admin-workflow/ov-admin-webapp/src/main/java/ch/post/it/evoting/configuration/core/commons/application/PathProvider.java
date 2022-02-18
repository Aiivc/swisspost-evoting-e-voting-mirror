/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import java.io.File;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class PathProvider.
 */
public class PathProvider {

	/**
	 * The Constant APPLICATION_FILES_FOLDER.
	 */
	private static final String APPLICATION_FILES_FOLDER = "admin-portal";
	/**
	 * The Constant APPLICATION_CONFIG_FILES.
	 */
	private static final String APPLICATION_CONFIG_FILES = "config.properties";
	/**
	 * The Constant BASE_FOLDER.
	 */
	private static final String BASE_FOLDER;
	private static final String H2_DATABASE_FOLDER;

	static {
		BASE_FOLDER = System.getProperty("catalina.base") + File.separator + "conf";

		H2_DATABASE_FOLDER = System.getProperty("catalina.base") + File.separator + "h2" + File.separator + "admin" + File.separator;
	}

	/**
	 * Gets the application files folder.
	 *
	 * @return the application files folder
	 */
	public static String getApplicationFilesFolder() {

		LogUtil.info("Gets the Application Files Folder " + BASE_FOLDER + File.separator + APPLICATION_FILES_FOLDER + File.separator
				+ APPLICATION_CONFIG_FILES);

		return BASE_FOLDER + File.separator + APPLICATION_FILES_FOLDER + File.separator + APPLICATION_CONFIG_FILES;
	}

	public static String getH2DatabaseFolder() {
		LogUtil.info("Gets the H2 database folder " + H2_DATABASE_FOLDER);

		return H2_DATABASE_FOLDER;
	}
}
