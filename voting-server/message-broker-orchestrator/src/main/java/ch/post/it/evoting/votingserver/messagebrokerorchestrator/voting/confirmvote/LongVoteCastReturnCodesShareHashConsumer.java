/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.aggregator.AggregatorService;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.CommandFacade;

@Component
public class LongVoteCastReturnCodesShareHashConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareHashConsumer.class);
	private final CommandFacade commandFacade;
	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;
	private final Hash hash;

	public LongVoteCastReturnCodesShareHashConsumer(
			final CommandFacade commandFacade,
			final ObjectMapper objectMapper,
			final AggregatorService aggregatorService, Hash hash) {
		this.commandFacade = commandFacade;
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
		this.hash = hash;
	}

	@RabbitListener(queues = "#{queueNameResolver.get(\"CREATE_LVCC_SHARE_HASH_RESPONSE_PATTERN\")}")
	public void consumer(final Message message) throws IOException {

		LOGGER.info("Received LVCC share hash response.");

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id should not be null");

		final byte[] encodedResponse = message.getBody();
		final ControlComponenthlVCCPayload controlComponenthlVCCPayload = objectMapper.readValue(encodedResponse,
				ControlComponenthlVCCPayload.class);
		final ContextIds contextIds = controlComponenthlVCCPayload.getConfirmationKey().contextIds();
		final int nodeId = controlComponenthlVCCPayload.getNodeId();

		LOGGER.info("Received LVCC share hash response for [contextIds : {}, nodeId : {}].", contextIds, nodeId);

		final BigInteger confirmationKeyValue = controlComponenthlVCCPayload.getConfirmationKey().element().getValue();
		final String confirmationKeyAsString = Base64.getEncoder().encodeToString(hash.recursiveHash(HashableBigInteger.from(confirmationKeyValue)));

		final String contextId = String.join("-",
				Arrays.asList(contextIds.electionEventId(), contextIds.verificationCardSetId(), contextIds.verificationCardId(), confirmationKeyAsString));

		commandFacade.saveResponse(encodedResponse, correlationId, contextId, Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH, nodeId);

		aggregatorService.notifyPartialResponseReceived(correlationId, contextId);
	}
}
