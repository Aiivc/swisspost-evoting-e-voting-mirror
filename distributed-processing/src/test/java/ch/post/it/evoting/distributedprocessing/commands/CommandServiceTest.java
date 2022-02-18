/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.distributedprocessing.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@Disabled("Test takes more than 30 minutes on Jenkins. To be fixed.")
@ExtendWith(SpringExtension.class)
@SpringBootTest()
class CommandServiceTest {

	@Autowired
	CommandService commandService;

	@BeforeAll
	public static void bootstrap(
			@Autowired
			final
			CommandService commandService) throws NoSuchAlgorithmException {

		final CommandId commandIdOneNodeOne = new CommandId()
				.setCorrelationId("1")
				.setContextId("unique-id-1")
				.setContext("key-generation")
				.setNodeId(1)
				.createCommandId();

		final CommandId commandIdOneNodeTwo = new CommandId()
				.setCorrelationId("1")
				.setContextId("unique-id-1")
				.setContext("key-generation")
				.setNodeId(2)
				.createCommandId();

		final SecureRandom secureRandom = SecureRandom.getInstanceStrong();
		final byte[] requestPayload = new byte[10];

		secureRandom.nextBytes(requestPayload);
		commandService.saveRequest(commandIdOneNodeOne, requestPayload);
		commandService.saveRequest(commandIdOneNodeTwo, requestPayload);
	}

	@Test
	void findIdenticalCommand() {
		final CommandId commandIdOneNodeOne = new CommandId()
				.setCorrelationId("1")
				.setContextId("unique-id-1")
				.setContext("key-generation")
				.setNodeId(1)
				.createCommandId();

		final Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandIdOneNodeOne);
		assertTrue(identicalCommand.isPresent());
	}

	@Test
	void findSemanticallyIdenticalCommand() {
		final CommandId commandIdOneNodeTwo = new CommandId()
				.setCorrelationId("2")
				.setContextId("unique-id-1")
				.setContext("key-generation")
				.setNodeId(1)
				.createCommandId();

		final Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandIdOneNodeTwo);
		assertFalse(identicalCommand.isPresent());

		final Optional<Command> semanticallyIdenticalCommand = commandService.findSemanticallyIdenticalCommand(commandIdOneNodeTwo);
		assertTrue(semanticallyIdenticalCommand.isPresent());
	}

	@Test
	void failToFindCommand() {
		final CommandId commandIdTwoNodeTwo = new CommandId()
				.setCorrelationId("1")
				.setContextId("unique-id-2")
				.setContext("key-generation")
				.setNodeId(1)
				.createCommandId();

		final Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandIdTwoNodeTwo);
		assertFalse(identicalCommand.isPresent());

		final Optional<Command> semanticallyIdenticalCommand = commandService.findSemanticallyIdenticalCommand(commandIdTwoNodeTwo);
		assertFalse(semanticallyIdenticalCommand.isPresent());
	}

	@Test
	void saveResponseSuccessfullyFindRequest() throws NoSuchAlgorithmException {
		final String contextId = "unique-id-1";
		final String context = "key-generation";
		final CommandId commandIdOneNodeOne = new CommandId()
				.setCorrelationId("1")
				.setContextId(contextId)
				.setContext(context)
				.setNodeId(1)
				.createCommandId();

		final boolean requestForContextIdAndContextAlreadyPresent = commandService.isRequestForContextIdAndContextAlreadyPresent(contextId, context);
		assertTrue(requestForContextIdAndContextAlreadyPresent);

		final SecureRandom secureRandom = SecureRandom.getInstanceStrong();

		final byte[] responsePayload = new byte[10];
		secureRandom.nextBytes(responsePayload);
		final Command command = commandService.saveResponse(commandIdOneNodeOne, responsePayload);
		assertNotNull(command.getResponsePayload());

	}

	@Test
	void saveResponseFailingToFindRequest() throws NoSuchAlgorithmException {
		final CommandId commandIdOneNodeOne = new CommandId()
				.setCorrelationId("3")
				.setContextId("unique-id-1")
				.setContext("key-generation")
				.setNodeId(1)
				.createCommandId();

		final SecureRandom secureRandom = SecureRandom.getInstanceStrong();

		final byte[] responsePayload = new byte[10];
		secureRandom.nextBytes(responsePayload);
		assertThrows(IllegalStateException.class, () -> commandService.saveResponse(commandIdOneNodeOne, responsePayload));

	}

	@Test
	void findAllMessagesWithCorrelationId() {
		final String correlationId = "1";
		final List<Command> allMessagesWithCorrelationId = commandService.findAllCommandsWithCorrelationId(correlationId);
		assertEquals(2, allMessagesWithCorrelationId.size());
	}
}