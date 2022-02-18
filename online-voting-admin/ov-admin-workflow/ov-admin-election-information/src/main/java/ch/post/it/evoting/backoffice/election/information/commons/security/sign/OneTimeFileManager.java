/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.security.sign;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;

public class OneTimeFileManager {

	public static final String ONE_TIME_FILE_DIRECTORY = "onetimefiledirectory";

	private static final String ONE_TIME_FILE_FILENAME = "ap_onetimefile.properties";

	private static final String ONE_TIME_FILE_PROPERTY_PW = "ap_sign_request_keystore_password";

	private char[] password;

	private OneTimeFileManager() {
		init();
	}

	public static OneTimeFileManager getInstance() {
		return Holder.INSTANCE;
	}

	private void init() {

		LogUtil.info("Initializing OneTimeFileManager...");

		// Read system property to get the path to the expected file.
		final String oneTimeFileDirectory = System.getProperty(ONE_TIME_FILE_DIRECTORY);

		// Verify if the path and the file exists
		final Path otfPath = Paths.get(oneTimeFileDirectory, ONE_TIME_FILE_FILENAME);
		if (Files.exists(otfPath)) {
			// Read the file as a property file and get the expected property containing the password
			final Properties prop = loadPropertiesFromFile(otfPath.toAbsolutePath().toString());

			final String passwordStr = prop.getProperty(ONE_TIME_FILE_PROPERTY_PW);

			password = passwordStr.toCharArray();

			// Delete file
			deleteFileIfExists(otfPath);

		} else {
			LogUtil.error("One Time File does NOT exists on path: " + otfPath.toAbsolutePath().toString());
			password = "".toCharArray();
		}

		LogUtil.info("OneTimeFileManager initialized.");
	}

	public char[] getPassword() {
		return password;
	}

	private Properties loadPropertiesFromFile(final String passwordsFilePath) {
		final Properties prop = new Properties();
		try (final InputStream in = new FileInputStream(passwordsFilePath)) {
			prop.load(in);
		} catch (final IOException e) {
			final String errorMsg = "Error while trying to load properties. Message: " + e.getMessage();
			LogUtil.error(errorMsg);
			throw new CryptoLibException(errorMsg + ", error: " + e.getMessage(), e);
		}
		return prop;
	}

	private boolean deleteFileIfExists(final Path pathOfFileToDelete) {

		if (!Files.exists(pathOfFileToDelete)) {
			return true;
		}

		try {
			Files.delete(pathOfFileToDelete);
		} catch (final IOException e) {
			LogUtil.warn(e, "non-fatal error - failed to delete file: " + pathOfFileToDelete.toAbsolutePath().toString());
			return false;
		}
		return true;
	}

	private static class Holder {
		static final OneTimeFileManager INSTANCE = new OneTimeFileManager();
	}

}
