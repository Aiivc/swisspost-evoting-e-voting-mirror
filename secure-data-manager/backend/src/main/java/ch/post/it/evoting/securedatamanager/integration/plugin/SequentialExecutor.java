/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.integration.plugin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;

@Service
public class SequentialExecutor {

	private static final Logger LOGGER = LoggerFactory.getLogger(SequentialExecutor.class);

	public void execute(final List<String> commands, final Parameters parameters, final ExecutionListener listener) {

		for (final String command : commands) {
			String mockCommand = command;
			try {
				// Replace the parameters.
				final String[] partialCommands = replaceParameters(command, parameters);
				final String fullCommand = partialCommands[0];
				mockCommand = partialCommands[1];

				final String[] cmdarray = tokenizeCommandIgnoringQuotedParameters(fullCommand);

				// Remove unwanted environment variable that will be inherited by the child process.
				final String[] envp = buildCommandEnv();

				// Execute the command.
				final Process proc = Runtime.getRuntime().exec(cmdarray, envp);

				final InputStream isIn = proc.getInputStream();
				consumeProcessStream(isIn, listener);

				final StringBuilder stringBuilder = new StringBuilder();
				final InputStream isError = proc.getErrorStream();
				consumeProcessStream(isError, stringBuilder);

				final int exitValue = proc.waitFor();
				detectError(exitValue, stringBuilder, mockCommand, listener);

			} catch (final IllegalArgumentException e) {
				listener.onError(ResultCode.UNEXPECTED_ERROR.value());
				listener.onMessage(e.getMessage());
				LOGGER.error("Error '{}' when executing command: {} : {}", ResultCode.UNEXPECTED_ERROR.value(), mockCommand, e);
			} catch (final RuntimeException | IOException e) {
				listener.onError(ResultCode.GENERAL_ERROR.value());
				listener.onMessage(e.getMessage());
				LOGGER.error("Error '{}' when executing command: {} : {}", ResultCode.GENERAL_ERROR.value(), mockCommand, e);
			} catch (final InterruptedException e) {
				LOGGER.warn("Got interrupted when executing command: {}", mockCommand);
				Thread.currentThread().interrupt();
			}
		}
	}

	/**
	 * This method is used to split a string command into its different parts or tokens.<br/>A command is composed of the following parts:
	 * <ol>
	 *     <li>a string without non-whitespace characters</li>
	 * 	   <li>a sequence of chars between double quote (").</li>
	 * </ol>
	 * <p>
	 * To split a command string into its different parts, instead of splitting based on the delimiters between the tokens, a pattern matching the
	 * different types of tokens is defined.<p/>
	 * The pattern is composes as follows:
	 * <ol>
	 *     <li>The first alternate matches the opening double quote, a sequence of anything but double quote (captured in group 1), then the closing double quote</li>
	 *     <li>The second alternate matches any sequence of non-whitespace characters, captured in group 2</li>
	 *     <li>The order of the alternates matter in this pattern</li>
	 * </ol>
	 * <br/>
	 * Note that this does not handle escaped double quotes within quoted segments. If you need to do this, then the pattern becomes more complicated, but the Matcher solution still works.
	 * As an example:
	 * <ol>
	 *   <ul>String command = "path -t \"value1, value2\"\targ1\targ2\n\t\t \"arg3\tX\"";</ul>
	 *   <ul>result: String[] cmd: ["path", "-t", "value1, value2", "arg1", "arg2", "arg3\tX"];</ul>
	 * </ol>
	 *
	 * @param command The string to be tokenized
	 * @return An array containing the command divided into tokens
	 */
	@VisibleForTesting
	String[] tokenizeCommandIgnoringQuotedParameters(final String command) {
		final String tokenRegex = "\"([^\"]*)\"|(\\S+)";

		final Matcher m = Pattern.compile(tokenRegex).matcher(command);
		final List<String> commandList = new ArrayList<>();
		while (m.find()) {
			if (m.group(1) != null) {
				// Quoted group
				commandList.add(m.group(1));
			} else {
				// Plain group
				commandList.add(m.group(2));
			}
		}

		return commandList.toArray(new String[0]);
	}

	private String[] buildCommandEnv() {
		// Get the current environment variables into a modifiable map.
		final Map<String, String> env = System.getenv();
		final Map<String, String> modifiable = new HashMap<>(env);

		// Some variables logging is polluting the error stream of the child process.
		// JAVA_TOOL_OPTIONS must not be inherited otherwise it will be tried to attach two debuggers to the same jvm on the same port.
		modifiable.remove("JAVA_TOOL_OPTIONS");

		return modifiable.entrySet().stream().map(Object::toString).toArray(String[]::new);
	}

	private void consumeProcessStream(final InputStream is, final StringBuilder sb) throws IOException {
		final String error = IOUtils.toString(is, StandardCharsets.UTF_8);
		sb.append(error);
	}

	private void consumeProcessStream(final InputStream is, final ExecutionListener listener) {
		try {
			final InputStreamReader isr = new InputStreamReader(is);
			final BufferedReader br = new BufferedReader(isr);
			String line;
			LOGGER.debug("Plugin Output ----->>");
			while ((line = br.readLine()) != null) {
				if (line.contains("ERROR")) {
					LOGGER.warn("Plugin execution may have generated an error --->> {}", line);
					listener.onProgress(line);
					listener.onError(-1);
				} else {
					LOGGER.debug(line);
					listener.onProgress(line);
				}
			}
			LOGGER.debug("<<----- Plugin Output");
		} catch (final IOException e) {
			LOGGER.warn("Failed to read plugin execution output", e);
		}
	}

	private String[] replaceParameters(final String command, final Parameters parameters) {
		String partialCommand = command;
		String replacedCommand = command;

		for (final KeyParameter key : KeyParameter.values()) {
			if (replacedCommand.contains(key.toString())) {
				final String value = parameters.getParam(key.name());
				if (value == null || value.isEmpty()) {
					throw new IllegalArgumentException("Parameter #" + key.name() + "# is null or empty");
				} else {
					replacedCommand = replacedCommand.replaceAll("#" + key + "#", value);
					if (key == KeyParameter.PRIVATE_KEY) {
						partialCommand = partialCommand.replaceAll("#" + key + "#", "PRIVATE_KEY");
					} else {
						partialCommand = partialCommand.replaceAll("#" + key + "#", value);
					}
				}
			}
		}

		return new String[] { replacedCommand, partialCommand };
	}

	/**
	 * In our plugin the error code is always '0' even if it fails internally (unless it throws an uncaught exception). Therefore, we have to infer
	 * the real exit value from the process outputstream and return it in the 'listener' object
	 */
	private void detectError(final int exitValue, final StringBuilder stringBuilder, final String mockCommand, final ExecutionListener listener) {

		final String errorOutput = stringBuilder.toString().trim();

		if (exitValue != 0 || errorOutput.length() > 0) {
			if (exitValue != 0) {
				listener.onError(exitValue);
			} else {
				try {
					final int actualError = Integer.parseInt(errorOutput);
					listener.onError(actualError);
				} catch (final NumberFormatException e) {
					listener.onError(ResultCode.GENERAL_ERROR.value());
				}
			}
			listener.onMessage("Failed to execute: " + mockCommand);
			LOGGER.error("ExitCode '{}' when executing command {} : {}", exitValue, mockCommand, errorOutput);
		}
	}
}
