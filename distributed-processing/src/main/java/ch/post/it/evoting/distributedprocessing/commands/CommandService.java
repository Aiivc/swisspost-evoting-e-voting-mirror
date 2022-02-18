/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.distributedprocessing.commands;

import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CommandService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CommandService.class);

	private final CommandRepository commandRepository;

	public CommandService(final CommandRepository commandRepository) {
		this.commandRepository = commandRepository;
	}

	public void saveRequest(final CommandId commandId, final byte[] payload) {
		checkNotNull(commandId);
		checkNotNull(payload);

		final Command command = new Command()
				.setContextId(commandId.getContextId())
				.setContext(commandId.getContext())
				.setCorrelationId(commandId.getCorrelationId())
				.setNodeId(commandId.getNodeId())
				.setRequestPayload(payload)
				.setRequestDateTime(LocalDateTime.now())
				.createCommand();
		commandRepository.save(command);
	}

	public boolean isRequestForContextIdAndContextAlreadyPresent(final String contextId, final String context) {
		checkNotNull(contextId);
		checkNotNull(context);

		return commandRepository.existsByContextIdAndContext(contextId, context);
	}

	public Command saveResponse(final CommandId commandId, final byte[] responsePayload) {
		checkNotNull(commandId);
		checkNotNull(responsePayload);

		final Command command = findCommand(commandId);
		command.setResponsePayload(responsePayload);
		command.setResponseDateTime(LocalDateTime.now());
		return commandRepository.save(command);
	}

	private Command findCommand(final CommandId commandId) {
		checkNotNull(commandId);

		final Optional<Command> message = commandRepository.findById(commandId);
		return message.orElseThrow(() -> new IllegalStateException(String.format("Could not find a matching command. [CommandId: %s]", commandId)));
	}

	public List<Command> findAllCommandsWithCorrelationId(final String correlationId) {
		checkNotNull(correlationId);

		return commandRepository.findAllByCorrelationId(correlationId);
	}

	public List<Command> findAllCommandsWithResponsePayload(final String correlationId) {
		checkNotNull(correlationId);

		return commandRepository.findAllByCorrelationIdAndResponsePayloadIsNotNull(correlationId);
	}

	public Optional<Command> findIdenticalCommand(final CommandId commandId) {
		checkNotNull(commandId);

		final String contextId = commandId.getContextId();
		final String context = commandId.getContext();
		final String correlationId = commandId.getCorrelationId();
		final Integer nodeId = commandId.getNodeId();

		final Optional<Command> identicalCommand = commandRepository.findById(commandId);
		identicalCommand.ifPresent(
				c -> LOGGER.warn("An identical command has already been processed. [contextId: {}, context: {}, correlationId: {}, nodeId: {}]",
						contextId, context, correlationId, nodeId));

		return identicalCommand;
	}

	public Optional<Command> findSemanticallyIdenticalCommand(final CommandId commandId) {
		checkNotNull(commandId);

		final String contextId = commandId.getContextId();
		final String context = commandId.getContext();
		final String correlationId = commandId.getCorrelationId();
		final Integer nodeId = commandId.getNodeId();

		final Optional<Command> identicalCommand = commandRepository.findByContextIdAndContextAndNodeId(contextId, context, nodeId);
		identicalCommand.ifPresent(
				c -> LOGGER.warn(
						"A semantically identical request has already been processed. [contextId: {}, context {}, original correlationId: {}, nodeId {}]",
						contextId, context, correlationId, nodeId));

		return identicalCommand;
	}
}
