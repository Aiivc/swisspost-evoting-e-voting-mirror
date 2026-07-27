/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponent.commandmessaging.CommandEntity;
import ch.post.it.evoting.controlcomponent.commandmessaging.CommandId;
import ch.post.it.evoting.controlcomponent.commandmessaging.CommandRepository;
import ch.post.it.evoting.controlcomponent.commandmessaging.Context;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;

@DisplayName("DisputeResolverCommandService")
class DisputeResolverCommandServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static CommandRepository commandRepository;
	private static CommandEntity commandEntity;
	private static DisputeResolverCommandService service;

	private CommandId commandId;

	@BeforeAll
	static void setUpAll() {
		commandRepository = mock(CommandRepository.class);
		commandEntity = mock(CommandEntity.class);
		service = new DisputeResolverCommandService(commandRepository);
	}

	@Nested
	@DisplayName("deleteSemanticallyIdenticalCommand with")
	class DeleteSemanticallyIdenticalCommandTest {

		@BeforeEach
		void setUp() {
			reset(commandRepository);
			commandId = CommandId.builder()
					.contextId(String.join("-", uuidGenerator.generate(), uuidGenerator.generate()))
					.context(Context.MIXING_TALLY_GET_MIXNET_INITIAL_CIPHERTEXTS.toString())
					.nodeId(1)
					.build();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> service.deleteSemanticallyIdenticalCommand(null));
		}

		@Test
		@DisplayName("a single semantically identical command is deleted")
		void deletesSingleMatch() {
			when(commandRepository.findAllByContextIdAndContextAndNodeId(commandId.getContextId(), commandId.getContext(), commandId.getNodeId()))
					.thenReturn(List.of(commandEntity));

			assertDoesNotThrow(() -> service.deleteSemanticallyIdenticalCommand(commandId));

			verify(commandRepository).delete(commandEntity);
		}

		@Test
		@DisplayName("no matching command returns false")
		void returnsFalseWhenNoMatch() {
			when(commandRepository.findAllByContextIdAndContextAndNodeId(commandId.getContextId(), commandId.getContext(), commandId.getNodeId()))
					.thenReturn(List.of());

			assertFalse(service.deleteSemanticallyIdenticalCommand(commandId));

			verify(commandRepository, never()).delete(any());
		}

		@Test
		@DisplayName("more than one matching command throws an IllegalStateException")
		void throwsWhenMultipleMatches() {
			when(commandRepository.findAllByContextIdAndContextAndNodeId(commandId.getContextId(), commandId.getContext(), commandId.getNodeId()))
					.thenReturn(List.of(commandEntity, commandEntity));

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> service.deleteSemanticallyIdenticalCommand(commandId));

			assertEquals(String.format(
					"There must be at most one matching exactly-once command entity for the given command id. [commandId: %s, found: %s]", commandId,
					2), exception.getMessage());
		}
	}
}
