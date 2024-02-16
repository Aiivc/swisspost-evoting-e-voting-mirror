/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class MainParametersProcessorTest {

	@Test
	void processEmptyCommand() throws IOException {
		final Command process;
		try (final ByteArrayOutputStream output = new ByteArrayOutputStream()) {

			System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
			process = MainParametersProcessor.process(new String[0]);
		}
		assertNull(process);
	}

	@Test
	void parseCommandWithParameterWithoutRequiredValue() throws IOException {
		final Command process;
		try (final ByteArrayOutputStream output = new ByteArrayOutputStream()) {

			System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
			final String[] params = new String[] { "-genUUID", "-num", };
			process = MainParametersProcessor.process(params);
		}
		assertNull(process);
	}

	@Test
	void parseHelpCommand() throws IOException {
		final Command process;
		try (final ByteArrayOutputStream output = new ByteArrayOutputStream()) {

			System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
			final String[] params = new String[] { "-h", };
			process = MainParametersProcessor.process(params);
		}

		assertNotNull(process);
		assertEquals(MutuallyExclusiveCommand.HELP, process.getIdentifier());
	}

	@Test
	void parseWrongCommand() throws IOException {
		final Command process;
		try (final ByteArrayOutputStream output = new ByteArrayOutputStream()) {

			System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
			final String[] params = new String[] { "-genUUID", "-genEncryptionParametersAndPrimes", "-p", };
			process = MainParametersProcessor.process(params);
		}
		assertNull(process);
	}
}
