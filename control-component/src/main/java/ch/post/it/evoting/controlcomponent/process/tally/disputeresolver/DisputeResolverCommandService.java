/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponent.commandmessaging.CommandEntity;
import ch.post.it.evoting.controlcomponent.commandmessaging.CommandId;
import ch.post.it.evoting.controlcomponent.commandmessaging.CommandRepository;

/**
 * Capable of deleting exactly-once commands so that their request can be processed anew. This service is reserved exceptionally for the dispute
 * resolution process: this bean only exists under the {@code dispute-resolution} profile, so that outside of it the exactly-once guarantee of the
 * command messaging remains inviolable.
 */
@Service
@Profile("dispute-resolution")
public class DisputeResolverCommandService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DisputeResolverCommandService.class);

	private final CommandRepository commandRepository;

	public DisputeResolverCommandService(final CommandRepository commandRepository) {
		this.commandRepository = commandRepository;
	}

	/**
	 * Deletes the command, if it exists, that is semantically identical to the given command id, i.e. that share the same context id, context and
	 * node id regardless of its correlation id. Discarding it allows the corresponding request to be processed anew instead of being replayed with a
	 * stale response computed before the dispute was resolved.
	 * <p>
	 * A command can be missing in the case the ballot box was not yet processed by the control component, and the dispute resolution process is
	 * trying to delete a command that was never sent to the control component.
	 *
	 * @param commandId the command id whose semantically identical command must be deleted. Must be non-null.
	 * @return {@code true} if a command was deleted, {@code false} if no command was found to delete.
	 * @throws NullPointerException  if {@code commandId} is null.
	 * @throws IllegalStateException if more than one command entity matches the given command id.
	 */
	public boolean deleteSemanticallyIdenticalCommand(final CommandId commandId) {
		checkNotNull(commandId);

		final List<CommandEntity> commandEntities = commandRepository.findAllByContextIdAndContextAndNodeId(commandId.getContextId(),
				commandId.getContext(), commandId.getNodeId());

		checkState(commandEntities.size() <= 1,
				"There must be at most one matching exactly-once command entity for the given command id. [commandId: %s, found: %s]", commandId,
				commandEntities.size());

		if (commandEntities.isEmpty()) {
			LOGGER.debug("No semantically identical exactly-once command found to delete. [commandId: {}]", commandId);
			return false;
		}

		commandRepository.delete(commandEntities.getFirst());

		LOGGER.debug("Deleted semantically identical exactly-once command. [commandId: {}]", commandId);

		return true;
	}
}
