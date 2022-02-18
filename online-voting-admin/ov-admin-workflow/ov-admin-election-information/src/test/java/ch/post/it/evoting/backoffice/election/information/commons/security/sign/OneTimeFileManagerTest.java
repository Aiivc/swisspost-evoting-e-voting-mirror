/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.security.sign;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.io.FileUtils;
import org.junit.Assert;
import org.junit.Test;

public class OneTimeFileManagerTest {

	private final String expectedPassword = "B2ITIG6QLGRKIXY5L2URD2BSOW7UN57S";
	private Path tempDirectory;
	private Path sourceTestFilesPath;

	private static Path getPathOfFileInResources(final Path path) throws URISyntaxException {
		final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		final URL resource = classLoader.getResource(path.toString());
		return Paths.get(resource.toURI());
	}

	private void copyTestFiles() throws IOException, URISyntaxException {
		sourceTestFilesPath = getPathOfFileInResources(Paths.get("OneTimeFileManagerTest"));
		tempDirectory = Files.createTempDirectory("OneTimeFileManagerTest");
		FileUtils.copyDirectory(sourceTestFilesPath.toFile(), tempDirectory.toFile());
	}

	@Test
	public void testHappyPath() throws IOException, URISyntaxException {
		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		final OneTimeFileManager oneTimeFileManager = OneTimeFileManager.getInstance();

		final char[] retrievedPassword = oneTimeFileManager.getPassword();

		Assert.assertEquals(expectedPassword, new String(retrievedPassword));

	}

	@Test
	public void testSamePasswordAcrossInstances() throws IOException, URISyntaxException {
		copyTestFiles();

		System.setProperty(OneTimeFileManager.ONE_TIME_FILE_DIRECTORY, tempDirectory.toAbsolutePath().toString());

		Assert.assertEquals(new String(OneTimeFileManager.getInstance().getPassword()), new String(OneTimeFileManager.getInstance().getPassword()));

	}
}
