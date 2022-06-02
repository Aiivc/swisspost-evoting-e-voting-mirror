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
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesSharePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.aggregator.AggregatorService;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.CommandFacade;

@Component
public class LongVoteCastReturnCodesShareConsumer {
	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareConsumer.class);
	private final CommandFacade commandFacade;
	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;

	public LongVoteCastReturnCodesShareConsumer(CommandFacade commandFacade, ObjectMapper objectMapper, AggregatorService aggregatorService) {
		this.commandFacade = commandFacade;
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
	}

	@RabbitListener(queues = "#{queueNameResolver.get(\"VERIFY_LVCC_SHARE_HASH_RESPONSE_PATTERN\")}")
	public void consumer(final Message message) throws IOException {

		LOGGER.debug("Started processing LVCC share response.");

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id should not be null");

		final byte[] encodedResponse = message.getBody();
		final LongVoteCastReturnCodesSharePayload longVoteCastReturnCodesSharePayload =
				objectMapper.readValue(encodedResponse, LongVoteCastReturnCodesSharePayload.class);

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = longVoteCastReturnCodesSharePayload.getLongVoteCastReturnCodesShare();
		final String electionEventId = longVoteCastReturnCodesShare.electionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesShare.verificationCardSetId();
		final String verificationCardId = longVoteCastReturnCodesShare.verificationCardId();
		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		final int nodeId = longVoteCastReturnCodesShare.nodeId();

		LOGGER.info("Received LVCC share response for [eeid : {}, verificationCardSetId : {}, verificationCardId : {}, nodeId : {}].",
				electionEventId, verificationCardSetId, verificationCardId, nodeId);

		commandFacade.saveResponse(encodedResponse, correlationId, contextId, Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH, nodeId);

		aggregatorService.notifyPartialResponseReceived(correlationId, contextId);
	}
}
