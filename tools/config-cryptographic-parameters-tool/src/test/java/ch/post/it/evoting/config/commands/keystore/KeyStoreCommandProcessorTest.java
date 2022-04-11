/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.config.commands.keystore;

import static ch.post.it.evoting.config.commands.keystore.ParametersMapGenerator.getMapWithAllParameter;
import static ch.post.it.evoting.config.commands.keystore.ParametersMapGenerator.mapToParameters;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ch.post.it.evoting.config.Application;
import ch.post.it.evoting.config.CommandParameter;
import ch.post.it.evoting.config.Parameters;

@SpringJUnitConfig(classes = Application.class)
class KeyStoreCommandProcessorTest {

	@Autowired
	KeyStoreCommandProcessor processor;

	@TempDir
	Path tempDir;

	@Test
	void provideOutputDirWhichAlreadyExist_exceptionIsThrown() throws IOException {
		// given
		final Path outputPath = tempDir.resolve("output");
		Files.createDirectory(outputPath);

		final Map<String, String> parametersMap = getMapWithAllParameter();
		parametersMap.put(CommandParameter.OUT.getParameterName(), outputPath.toString());
		final Parameters parameters = mapToParameters(parametersMap);

		// when / then
		assertThatThrownBy(() -> processor.accept(parameters))
				.isInstanceOf(UncheckedIOException.class) ;
	}
}