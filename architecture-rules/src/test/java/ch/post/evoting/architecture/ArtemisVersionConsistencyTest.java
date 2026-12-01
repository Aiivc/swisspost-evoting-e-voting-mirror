/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.evoting.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * Test to ensure that the Artemis version in the message-broker Dockerfile matches the artemis-jakarta-client.version property in
 * evoting-dependencies/pom.xml.
 * <p>
 * This prevents E2E test failures caused by version mismatches between the Maven dependency and the Docker image.
 */
class ArtemisVersionConsistencyTest {

	private static final Path PROJECT_ROOT = Paths.get("").toAbsolutePath().getParent();
	private static final Path DEPENDENCIES_POM = PROJECT_ROOT.resolve("evoting-dependencies/pom.xml");
	private static final Path MESSAGE_BROKER_DOCKERFILE = PROJECT_ROOT.resolve("message-broker/Dockerfile");

	@Test
	void artemisVersionInDockerfileShouldMatchPomProperty() throws IOException {
		// Read artemis version from POM
		final String pomContent = Files.readString(DEPENDENCIES_POM);
		final Pattern pomPattern = Pattern.compile("<artemis-jakarta-client\\.version>(\\d+\\.\\d+\\.\\d+)</artemis-jakarta-client\\.version>");
		final Matcher pomMatcher = pomPattern.matcher(pomContent);
		assertTrue(pomMatcher.find(), "Could not find artemis-jakarta-client.version property in " + DEPENDENCIES_POM);
		final String pomVersion = pomMatcher.group(1);

		// Read artemis version from Dockerfile, the image may be prefixed by the DOCKER_REGISTRY build argument
		final String dockerfileContent = Files.readString(MESSAGE_BROKER_DOCKERFILE);
		final Pattern dockerPattern = Pattern.compile("FROM (?:\\$\\{DOCKER_REGISTRY\\})?apache/artemis:(\\d+\\.\\d+\\.\\d+)");
		final Matcher dockerMatcher = dockerPattern.matcher(dockerfileContent);
		assertTrue(dockerMatcher.find(), "Could not find artemis version in " + MESSAGE_BROKER_DOCKERFILE);
		final String dockerVersion = dockerMatcher.group(1);

		// Compare versions
		assertEquals(pomVersion, dockerVersion,
				String.format(
						"Artemis version mismatch detected! This will cause E2E test failures.%n" +
								"  POM version (artemis-jakarta-client.version): %s%n" +
								"  Dockerfile version: %s%n" +
								"  Please synchronize the versions",
						pomVersion, dockerVersion
				)
		);
	}
}
