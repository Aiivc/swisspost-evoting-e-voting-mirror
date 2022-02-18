/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.sendvote;

import java.io.UncheckedIOException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.returncodes.CombinedPartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;

@Component
public class ReturnCodesLCCShareContributionsProducer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesLCCShareContributionsProducer.class);

	private static final String RABBITMQ_EXCHANGE = "evoting-exchange";
	private static final String ROUTING_KEY_PREFIX = "voting.return-codes.CreateLCCShareRequest";

	private final RabbitTemplate rabbitTemplate;
	private final ObjectMapper objectMapper;
	private final CommandService commandService;

	public ReturnCodesLCCShareContributionsProducer(final RabbitTemplate rabbitTemplate, final ObjectMapper objectMapper,
			final CommandService commandService) {
		this.rabbitTemplate = rabbitTemplate;
		this.objectMapper = objectMapper;
		this.commandService = commandService;
	}

	void send(final String contextId, final Context context, final String correlationId,
			final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPartiallyDecryptedEncryptedPCCPayload) {

		if (commandService.isRequestForContextIdAndContextAlreadyPresent(contextId, context.toString())) {
			LOGGER.warn("Request already sent [contextId: {}, context: {}]", contextId, context);
		}

		MessageBrokerOrchestratorApplication.NODE_IDS
				.forEach(nodeId -> {
					byte[] payload;
					try {
						payload = objectMapper.writeValueAsBytes(combinedPartiallyDecryptedEncryptedPCCPayload);

						CommandId commandId = new CommandId()
								.setContextId(contextId)
								.setContext(context.toString())
								.setCorrelationId(correlationId)
								.setNodeId(nodeId).createCommandId();

						commandService.saveRequest(commandId, payload);
					} catch (JsonProcessingException e) {
						throw new UncheckedIOException(e);
					}
					MessageProperties messageProperties = new MessageProperties();
					messageProperties.setCorrelationId(correlationId);
					Message message = new Message(payload, messageProperties);
					rabbitTemplate.send(RABBITMQ_EXCHANGE, String.join(".", Arrays.asList(ROUTING_KEY_PREFIX, String.valueOf(nodeId))), message);
					LOGGER.debug("Message sent. [contextId: {}, context: {}, nodeId: {}]", contextId, context, nodeId);
				});
	}
}
