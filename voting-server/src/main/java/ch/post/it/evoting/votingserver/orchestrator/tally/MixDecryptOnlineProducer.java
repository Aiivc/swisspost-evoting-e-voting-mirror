/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.tally;

import static ch.post.it.evoting.domain.SharedQueue.MIX_DEC_ONLINE_REQUEST_PATTERN;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRequestPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.votingserver.orchestrator.voting.CommandFacade;

@Service
public class MixDecryptOnlineProducer {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptOnlineProducer.class);

	private static final String RABBITMQ_EXCHANGE = "evoting-exchange";

	private final ObjectMapper objectMapper;
	private final CommandFacade commandFacade;
	private final RabbitTemplate rabbitTemplate;
	private final MixnetPayloadService mixnetPayloadService;

	public MixDecryptOnlineProducer(
			final ObjectMapper objectMapper,
			final CommandFacade commandFacade,
			final RabbitTemplate rabbitTemplate,
			final MixnetPayloadService mixnetPayloadService) {
		this.objectMapper = objectMapper;
		this.commandFacade = commandFacade;
		this.rabbitTemplate = rabbitTemplate;
		this.mixnetPayloadService = mixnetPayloadService;
	}

	@Transactional
	public boolean send(final String electionEventId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		// Get the nodeId where the mixing is at. Either 0 for not started, 1-2-3 for in progress and 4 for finished.
		final int currentNodeId = mixnetPayloadService.getMaxNodeId(electionEventId, ballotBoxId);

		if (currentNodeId == NODE_IDS.size()) {
			LOGGER.info("The ballot box is already mixed. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);
			return false;
		} else if (currentNodeId == 0) {
			LOGGER.info("Starting mixing. [electionEventId: {}, ballotBoxId: {}]", electionEventId, ballotBoxId);

			final String correlationId = UUID.randomUUID().toString();
			final int initialNodeId = 1;

			send(electionEventId, ballotBoxId, correlationId, initialNodeId, Collections.emptyList(), false);
		} else {
			LOGGER.info("Resuming mixing. [electionEventId: {}, ballotBoxId: {}, currentNodeId: {}]", electionEventId, ballotBoxId, currentNodeId);

			final List<ControlComponentShufflePayload> shufflePayloads = mixnetPayloadService.getControlComponentShufflePayloadsOrderByNodeId(
					electionEventId, ballotBoxId);
			// Retrieve the correlation id of the command for which the mixing stopped.
			final String correlationId = commandFacade.getCorrelationId(String.join("-", electionEventId, ballotBoxId), currentNodeId);

			final int nextNodeId = currentNodeId + 1;
			send(electionEventId, ballotBoxId, correlationId, nextNodeId, shufflePayloads, true);
		}

		return true;
	}

	@Transactional
	public void send(final String electionEventId, final String ballotBoxId, final String correlationId, final int nodeId,
			final List<ControlComponentShufflePayload> shufflePayloads, final boolean resuming) {

		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(correlationId);
		checkNotNull(shufflePayloads);
		checkArgument(NODE_IDS.contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);

		final MixDecryptOnlineRequestPayload mixDecryptOnlineRequestPayload =
				new MixDecryptOnlineRequestPayload(electionEventId, ballotBoxId, nodeId, shufflePayloads);

		final byte[] payload;
		try {
			payload = objectMapper.writeValueAsBytes(mixDecryptOnlineRequestPayload);
		} catch (final IOException e) {
			throw new UncheckedIOException("Failed to process the mixing DTO", e);
		}

		// When resuming the mixing, we used the correlation id of the command where it stopped. In this case, we already saved the request.
		if (!resuming) {
			final String contextId = String.join("-", electionEventId, ballotBoxId);
			commandFacade.saveRequestInNewTransaction(payload, correlationId, contextId, Context.MIXING_TALLY_MIX_DEC_ONLINE, nodeId);
		}

		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(correlationId);
		final Message message = new Message(payload, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, MIX_DEC_ONLINE_REQUEST_PATTERN + nodeId, message);
		LOGGER.info("Sent request [node: {}, correlationId:{}]", nodeId, correlationId);
	}
}
