/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.directtrusttool.cli.commands.keystore.KeyStoreCommandProcessor;

/**
 * Main class in charge of dispatching the main mutually exclusive commands to the relate command processor.
 */
@Service
public class ConfigurationCommandLine implements CommandLineRunner {

	private final KeyStoreCommandProcessor keyStoreCommandProcessor;

	public ConfigurationCommandLine(final KeyStoreCommandProcessor keyStoreCommandProcessor) {
		this.keyStoreCommandProcessor = keyStoreCommandProcessor;
	}

	@Override
	public void run(final String... args) {
		final Command processedCommand = MainParametersProcessor.process(args);

		if (processedCommand == null) {
			return;
		}

		final MutuallyExclusiveCommand action = processedCommand.getIdentifier();
		final Parameters parameters = processedCommand.getParameters();

		switch (action) {
		case HELP:
			// Nothing to do, is done inside MainParametersProcessor.process
			break;
		case GEN_KEY_STORE:
			keyStoreCommandProcessor.accept(parameters);
			break;
		default:
			throw new UnsupportedOperationException(String.format("The command '%s' has no implementation yet.", action.getCommandName()));
		}
	}
}
