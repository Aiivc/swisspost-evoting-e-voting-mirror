/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.commandmessaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = TestKeyStoreInitializer.class)
class CommandServiceTest {

	private static final String CONTEXT_KEY_GENERATION = "key-generation";
	private static final String CONTEXT_ID_ONE = "context-id-1";
	private static final String CORRELATION_ID_ONE = "1";
	private static final String CORRELATION_ID_THREE = "3";
	private static final int NODE_ID_ONE = 1;
	private static final int NODE_ID_2 = 2;

	private static SecureRandom secureRandom;

	@Autowired
	private CommandService commandService;

	@BeforeAll
	public static void bootstrap(
			@Autowired
			final CommandService commandService) {

		final CommandId commandIdOneNodeOne = CommandId.builder()
				.contextId(CONTEXT_ID_ONE)
				.context(CONTEXT_KEY_GENERATION)
				.correlationId(CORRELATION_ID_ONE)
				.nodeId(NODE_ID_ONE)
				.build();
		final CommandId commandIdOneNodeTwo = CommandId.builder()
				.contextId(CONTEXT_ID_ONE)
				.context(CONTEXT_KEY_GENERATION)
				.correlationId(CORRELATION_ID_ONE)
				.nodeId(NODE_ID_2)
				.build();

		secureRandom = new SecureRandom();
		final byte[] requestPayload = new byte[10];

		secureRandom.nextBytes(requestPayload);
		commandService.save(commandIdOneNodeOne, requestPayload, LocalDateTime.now(), new byte[] { 1, 2, 3 }, LocalDateTime.now());
		commandService.save(commandIdOneNodeTwo, requestPayload, LocalDateTime.now(), new byte[] { 1, 2, 3 }, LocalDateTime.now());
	}

	@Test
	void findIdenticalCommand() {
		final CommandId commandIdOneNodeOne = CommandId.builder().contextId(CONTEXT_ID_ONE).context(CONTEXT_KEY_GENERATION).correlationId(
						CORRELATION_ID_ONE).nodeId(NODE_ID_ONE)
				.build();

		final Optional<CommandEntity> identicalCommand = commandService.findIdenticalCommand(commandIdOneNodeOne);
		assertTrue(identicalCommand.isPresent());
	}

	@Test
	void findSemanticallyIdenticalCommand() {
		final CommandId commandIdOneNodeTwo = CommandId.builder().contextId(CONTEXT_ID_ONE).context(CONTEXT_KEY_GENERATION).correlationId("2").nodeId(
						NODE_ID_ONE)
				.build();

		final Optional<CommandEntity> identicalCommand = commandService.findIdenticalCommand(commandIdOneNodeTwo);
		assertFalse(identicalCommand.isPresent());

		final List<CommandEntity> semanticallyIdenticalCommandEntity = commandService.findSemanticallyIdenticalCommand(commandIdOneNodeTwo);
		assertEquals(1, semanticallyIdenticalCommandEntity.size());
	}

	@Test
	void failToFindCommand() {
		final CommandId commandIdTwoNodeTwo = CommandId.builder().contextId("unique-id-2").context(CONTEXT_KEY_GENERATION).correlationId(
						CORRELATION_ID_ONE).nodeId(NODE_ID_ONE)
				.build();

		final Optional<CommandEntity> identicalCommand = commandService.findIdenticalCommand(commandIdTwoNodeTwo);
		assertFalse(identicalCommand.isPresent());

		final List<CommandEntity> semanticallyIdenticalCommandEntity = commandService.findSemanticallyIdenticalCommand(commandIdTwoNodeTwo);
		assertEquals(0, semanticallyIdenticalCommandEntity.size());
	}

	@Test
	void findAllMessagesWithCorrelationId() {
		final List<CommandEntity> allMessagesWithCorrelationId = commandService.findAllCommandsWithCorrelationId(CORRELATION_ID_ONE);
		assertEquals(NODE_ID_2, allMessagesWithCorrelationId.size());
	}
}
