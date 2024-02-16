/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.List;

import org.apache.commons.cli.OptionGroup;
import org.junit.jupiter.api.Test;

class MutuallyExclusiveCommandTest {

	@Test
	void checkAllCommandsOptionGroupIsRight() {
		final OptionGroup options = MutuallyExclusiveCommand.getCommandsOptionGroup();
		final Collection<String> optionNames = options.getNames();
		assertEquals(2, optionNames.size());
		assertTrue(optionNames.contains(MutuallyExclusiveCommand.HELP.getCommandName()));
		assertTrue(optionNames.contains(MutuallyExclusiveCommand.GEN_KEY_STORE.getCommandName()));
	}

	@Test
	void checkHelpCommandParametersAreRight() {
		final List<CommandParameter> parameters = MutuallyExclusiveCommand.HELP.getCommandParameters();
		assertEquals(0, parameters.size());
	}
}
