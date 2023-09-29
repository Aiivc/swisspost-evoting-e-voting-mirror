/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.voting;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.commandmessaging.Command;
import ch.post.it.evoting.commandmessaging.CommandId;
import ch.post.it.evoting.commandmessaging.CommandRepository;
import ch.post.it.evoting.commandmessaging.CommandService;
import ch.post.it.evoting.commandmessaging.Context;

/**
 * Provides reusability and transactionality for command service.
 */
@Service
public class CommandFacade {

	private static final Logger LOGGER = LoggerFactory.getLogger(CommandFacade.class);

	private final CommandService commandService;
	private final CommandRepository commandRepository;

	public CommandFacade(final CommandService commandService,
			final CommandRepository commandRepository) {
		this.commandService = commandService;
		this.commandRepository = commandRepository;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveRequestInNewTransaction(final byte[] payload, final String correlationId, final String contextId, final Context context,
			final int nodeId) {
		saveRequest(payload, correlationId, contextId, context, nodeId);
	}

	@Transactional
	public void saveRequest(final byte[] payload, final String correlationId, final String contextId, final Context context,
			final int nodeId) {
		final CommandId commandId = CommandId.builder()
				.contextId(contextId)
				.context(context.toString())
				.correlationId(correlationId)
				.nodeId(nodeId)
				.build();
		commandService.saveRequest(commandId, payload);
		LOGGER.info("Saved request. [commandId: {}]", commandId);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public boolean saveResponse(final byte[] encodedResponse, final String correlationId, final String contextId, final Context context,
			final int nodeId) {

		final CommandId commandId = CommandId.builder()
				.contextId(contextId)
				.context(context.toString())
				.correlationId(correlationId)
				.nodeId(nodeId)
				.build();

		final List<Command> semanticallyIdenticalCommands = commandService.findSemanticallyIdenticalCommand(commandId);

		// Check if it is the first response for the whole context (ignoring correlation id).
		final boolean firstTimeResponseForContext = semanticallyIdenticalCommands.stream()
				.allMatch(semanticallyIdenticalCommand -> Objects.isNull(semanticallyIdenticalCommand.getResponsePayload()));

		final Optional<Command> identicalCommandOptional = semanticallyIdenticalCommands.stream()
				.filter(semanticallyIdenticalCommand -> semanticallyIdenticalCommand.getCorrelationId().equals(correlationId))
				.findFirst();

		return identicalCommandOptional
				.map(identicalCommand -> {
					final byte[] responsePayload = identicalCommand.getResponsePayload();

					// First time receiving a corresponding response for this correlation id, save it.
					if (responsePayload == null) {
						commandService.saveResponse(commandId, encodedResponse);
						LOGGER.info("Saved response. [commandId: {}]", commandId);
						return firstTimeResponseForContext;
					}

					// Otherwise check if response is duplicated or not. In both cases, discard response.
					if (Arrays.equals(encodedResponse, responsePayload)) {
						LOGGER.warn("Received duplicated response, doing nothing. [commandId: {}]", commandId);
					} else {
						LOGGER.error("New response does not match previous response. [commandId: {}]", commandId);
					}

					return false;
				})
				.orElseGet(() -> {
					LOGGER.warn("No request corresponding to this response found, doing nothing. [commandId: {}]", commandId);
					return false;
				});
	}

	/**
	 * Get all node responses.
	 *
	 * @param correlationId the id for which to search for the responses.
	 * @return the list of commands-
	 * @throws IllegalStateException if the number of commands found is not the expected.
	 */
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public List<Command> getAllNodesResponses(final String correlationId) {
		final List<Command> allMessagesWithCorrelationId = commandService.findAllCommandsWithResponsePayload(correlationId);
		if (allMessagesWithCorrelationId.size() != NODE_IDS.size()) {
			throw new IllegalStateException(String.format("The number of node response is invalid. [expected: %s, actual: %s]",
					NODE_IDS.size(), allMessagesWithCorrelationId.size()));
		}
		return allMessagesWithCorrelationId;
	}

	@Transactional
	public String getCorrelationId(final String contextId, final int nodeId) {
		return commandRepository.findCorrelationId(contextId, Context.MIXING_TALLY_MIX_DEC_ONLINE.toString(), nodeId)
				.orElseThrow();

	}

	@Transactional
	public List<String> getAllDistinctContextIdsByContextAndContextIdLike(final Context context, final String contextId) {
		checkNotNull(context);
		checkNotNull(contextId);

		return commandService.findAllDistinctContextIdsByContextAndContextIdLike(context, contextId);
	}
}
