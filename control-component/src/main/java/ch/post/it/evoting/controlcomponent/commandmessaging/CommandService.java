/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.commandmessaging;

import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@Service
public class CommandService {

	private final CommandRepository commandRepository;

	public CommandService(final CommandRepository commandRepository) {
		this.commandRepository = commandRepository;
	}

	public CommandEntity save(final CommandId commandId, final ImmutableByteArray requestPayload, final LocalDateTime requestDateTime,
			final ImmutableByteArray responsePayload, final LocalDateTime responseDateTime) {
		checkNotNull(commandId);
		checkNotNull(requestPayload);
		checkNotNull(responsePayload);

		final CommandEntity commandEntity = CommandEntity.builder()
				.commandId(commandId)
				.requestPayload(requestPayload)
				.requestDateTime(requestDateTime)
				.responsePayload(responsePayload)
				.responseDateTime(responseDateTime)
				.build();
		return commandRepository.save(commandEntity);
	}

	public ImmutableList<CommandEntity> findAllCommandsWithCorrelationId(final String correlationId) {
		checkNotNull(correlationId);

		return ImmutableList.from(commandRepository.findAllByCorrelationId(correlationId));
	}

	public Optional<CommandEntity> findIdenticalCommand(final CommandId commandId) {
		checkNotNull(commandId);

		return commandRepository.findById(commandId);
	}

	public ImmutableList<CommandEntity> findSemanticallyIdenticalCommand(final CommandId commandId) {
		checkNotNull(commandId);

		final String contextId = commandId.getContextId();
		final String context = commandId.getContext();
		final Integer nodeId = commandId.getNodeId();

		return ImmutableList.from(commandRepository.findAllByContextIdAndContextAndNodeId(contextId, context, nodeId));
	}
}
