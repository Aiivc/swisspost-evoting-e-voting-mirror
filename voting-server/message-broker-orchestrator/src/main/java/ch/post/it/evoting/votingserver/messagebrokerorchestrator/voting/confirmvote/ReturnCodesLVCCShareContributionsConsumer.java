/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.util.Arrays;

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
public class ReturnCodesLVCCShareContributionsConsumer {

	private final CommandFacade commandFacade;
	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;

	public ReturnCodesLVCCShareContributionsConsumer(final CommandFacade commandFacade,
			final ObjectMapper objectMapper,
			final AggregatorService aggregatorService) {
		this.commandFacade = commandFacade;
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
	}

	@RabbitListener(queues = "#{queueNameResolver.get(\"CREATE_LVCC_SHARE_RESPONSE_PATTERN\")}")
	public void consumer(final Message message) throws IOException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id should not be null");

		final byte[] encodedResponse = message.getBody();
		final LongVoteCastReturnCodesSharePayload longVoteCastReturnCodesSharePayload =
				objectMapper.readValue(encodedResponse, LongVoteCastReturnCodesSharePayload.class);

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = longVoteCastReturnCodesSharePayload.getLongVoteCastReturnCodesShare();
		final String contextId = String.join("-", Arrays.asList(longVoteCastReturnCodesShare.electionEventId(),
				longVoteCastReturnCodesShare.verificationCardSetId(), longVoteCastReturnCodesShare.verificationCardId()));

		final int nodeId = longVoteCastReturnCodesShare.nodeId();
		commandFacade.saveResponse(encodedResponse, correlationId, contextId, Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE, nodeId);

		aggregatorService.notifyPartialResponseReceived(correlationId, contextId);
	}
}
