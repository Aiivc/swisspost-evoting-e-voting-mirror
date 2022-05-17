/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShareHashResponsePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.aggregator.AggregatorService;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.CommandFacade;

@Component
public class LongVoteCastReturnCodesShareHashConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareHashConsumer.class);
	private final CommandFacade commandFacade;
	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;

	public LongVoteCastReturnCodesShareHashConsumer(CommandFacade commandFacade, ObjectMapper objectMapper, AggregatorService aggregatorService) {
		this.commandFacade = commandFacade;
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
	}

	@RabbitListener(queues = "#{queueNameResolver.get(\"CREATE_LVCC_SHARE_HASH_RESPONSE_PATTERN\")}")
	public void consumer(final Message message) throws IOException {

		LOGGER.info("Received LVCC share hash response.");

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id should not be null");

		final byte[] encodedResponse = message.getBody();
		final LongVoteCastReturnCodesShareHashResponsePayload longVoteCastReturnCodesShareHashResponsePayload = objectMapper.readValue(encodedResponse, LongVoteCastReturnCodesShareHashResponsePayload.class);
		ContextIds contextIds = longVoteCastReturnCodesShareHashResponsePayload.getContextIds();
		final int nodeId = longVoteCastReturnCodesShareHashResponsePayload.getNodeId();

		LOGGER.info("Received LVCC share hash response for [contextIds : {}, nodeId : {}].", contextIds, nodeId);

		final String contextId = String.join("-",
				Arrays.asList(contextIds.getElectionEventId(), contextIds.getVerificationCardSetId(), contextIds.getVerificationCardId()));

		commandFacade.saveResponse(encodedResponse, correlationId, contextId, Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH, nodeId);

		aggregatorService.notifyPartialResponseReceived(correlationId, contextId);
	}
}
