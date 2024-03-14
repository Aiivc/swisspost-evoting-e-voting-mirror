/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli.commands.keystore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.support.AnnotationConfigContextLoader;

import ch.post.it.evoting.directtrusttool.cli.Application;
import ch.post.it.evoting.directtrusttool.cli.CommandParameter;
import ch.post.it.evoting.directtrusttool.cli.Config;
import ch.post.it.evoting.directtrusttool.cli.Parameters;
import ch.post.it.evoting.integrationtests.keystore.TestKeyStoreInitializer;

@SpringJUnitConfig(classes = Application.class)
@ContextConfiguration(classes = Config.class, loader = AnnotationConfigContextLoader.class, initializers = TestKeyStoreInitializer.class)
class KeyStoreCommandProcessorTest {

	@Autowired
	KeyStoreCommandProcessor processor;

	@TempDir
	Path tempDir;

	@Test
	void provideOutputDirWhichAlreadyExist_creationIsSkippedWithoutException() throws IOException {
		final Path outputPath = tempDir.resolve("output");
		Files.createDirectory(outputPath);

		final Map<String, String> parametersMap = ParametersMapGenerator.getMapWithAllParameter();
		parametersMap.put(CommandParameter.OUT.getParameterName(), outputPath.toString());
		final Parameters parameters = ParametersMapGenerator.mapToParameters(parametersMap);

		processor.accept(parameters);

		try (final Stream<Path> list = Files.list(outputPath)) {
			assertEquals(3, list.count());
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "signing_keystore_alias_value.p12", "signing_pw_alias_value.txt", "signing_certificate_alias_value.crt" })
	void provideOutputDirWhichAlreadyExist_exceptionIsThrown(final String fileName) throws IOException {
		System.out.println("use directory " + tempDir.toString());
		final Map<String, String> parametersMap = ParametersMapGenerator.getMapWithAllParameter();
		final Path outputPath = tempDir.resolve("output");
		Files.createDirectory(outputPath);
		parametersMap.put(CommandParameter.OUT.getParameterName(), outputPath.toString());

		Files.createFile(outputPath.resolve(fileName));

		final Parameters parameters = ParametersMapGenerator.mapToParameters(parametersMap);

		Assertions.assertThrows(UncheckedIOException.class, () -> processor.accept(parameters));
	}
}
