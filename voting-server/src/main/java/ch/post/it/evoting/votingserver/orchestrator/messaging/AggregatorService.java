/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.messaging;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.BiConsumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.commandmessaging.CommandService;

@Service
public class AggregatorService {

	private static final Logger LOGGER = LoggerFactory.getLogger(AggregatorService.class);

	private final CommandService commandService;

	public AggregatorService(
			final CommandService commandService) {
		this.commandService = commandService;
	}

	/**
	 * Notifies that a partial response has been received. In the case the expected number of responses are received, this will trigger the consumer
	 * to handle the response.
	 *
	 * @param correlationId   the correlation id. Must be non-null.
	 * @param contextId       the context id. Must be non-null.
	 * @param payload         the payload. Must be non-null.
	 * @param responseHandler the response handler. A consumer handling the business to be executed once all messages are received. Must be non-null.
	 */
	@Transactional
	public <T> void notifyResponseReceived(final String correlationId, final String contextId, final T payload,
			final BiConsumer<String, T> responseHandler) {
		checkNotNull(correlationId);
		checkNotNull(contextId);
		checkNotNull(payload);
		checkNotNull(responseHandler);
		final int count = commandService.countAllCommandsWithResponsePayload(correlationId);
		if (count == NODE_IDS.size()) {
			LOGGER.info("All nodes have returned their contributions. [contextId: {}, correlationId: {}]", contextId, correlationId);
			responseHandler.accept(correlationId, payload);
		} else {
			LOGGER.info("Not all nodes have returned their contributions. [contextId: {}, correlationId: {}, count: {}]", contextId, correlationId,
					count);
		}
	}
}
