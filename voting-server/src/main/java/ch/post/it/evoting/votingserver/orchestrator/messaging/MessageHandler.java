/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.messaging;

import static ch.post.it.evoting.domain.SharedQueue.CONTROL_COMPONENT;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_MESSAGE_TYPE;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;

import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.domain.SharedQueue;
import ch.post.it.evoting.votingserver.orchestrator.voting.CommandFacade;

@Component
public class MessageHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(MessageHandler.class);

	private final List<Configuration<?, ?>> configurations;
	private final AggregatorService aggregatorService;
	private final CommandFacade commandFacade;
	private final JmsTemplate jmsTemplate;
	private final Serializer serializer;

	public MessageHandler(
			final AggregatorService aggregatorService,
			final CommandFacade commandFacade,
			final JmsTemplate jmsTemplate,
			final Serializer serializer,
			@Lazy
			final List<Configuration<?, ?>> configurations) {
		this.aggregatorService = aggregatorService;
		this.commandFacade = commandFacade;
		this.jmsTemplate = jmsTemplate;
		this.serializer = serializer;
		this.configurations = configurations;
	}

	public String generateCorrelationId() {
		return UUID.randomUUID().toString();
	}

	@Transactional
	public <T> String sendMessage(final T msg, final String correlationId) {
		checkNotNull(correlationId);
		return sendMessage(msg, correlationId, NODE_IDS);
	}

	@Transactional
	public <T> String sendMessage(final T msg) {
		return sendMessage(msg, generateCorrelationId(), NODE_IDS);
	}

	@Transactional
	public <T> String sendMessage(final T msg, final Integer nodeId) {
		return sendMessage(msg, generateCorrelationId(), Set.of(nodeId));
	}

	@Transactional
	public <T> String sendMessage(final T msg, final String correlationId, final Integer nodeId) {
		return sendMessage(msg, correlationId, Set.of(nodeId));
	}

	@SuppressWarnings("unchecked")
	protected <T, U> String sendMessage(final T msg, final String correlationId, final Set<Integer> nodes) {
		checkNotNull(msg);
		checkNotNull(nodes);

		final Configuration<T, U> configuration = (Configuration<T, U>) configurations.stream()
				.filter(config -> config.requestMessageType().equals(msg.getClass()))
				.collect(MoreCollectors.onlyElement());

		if (configuration.broadcastRequest()) {
			checkState(nodes.containsAll(NODE_IDS) && nodes.size() == NODE_IDS.size());
		} else {
			checkState(nodes.size() == 1);
		}

		final String contextId = configuration.requestContextIdGenerator().apply(msg);
		final Context context = configuration.context();
		final String queuePattern = CONTROL_COMPONENT;

		final byte[] payload = serializer.serialize(msg);

		nodes.forEach(nodeId -> commandFacade.saveRequest(payload, correlationId, contextId, context, nodeId));

		nodes.forEach(nodeId ->
				jmsTemplate.convertAndSend(queuePattern + nodeId, payload, jmsMessage -> {
					jmsMessage.setJMSCorrelationID(correlationId);
					jmsMessage.setStringProperty(MESSAGE_HEADER_MESSAGE_TYPE, msg.getClass().getName());
					return jmsMessage;
				})
		);

		return correlationId;
	}

	@SuppressWarnings("java:S2139") // Disable this rule to ensure, on purpose, that the exception is logged.
	@JmsListener(destination = SharedQueue.VOTING_SERVER)
	@Transactional
	public <T, U> void onMessage(final Message message) throws JMSException {
		try {
			checkNotNull(message);
			final String messageType = checkNotNull(message.getStringProperty(MESSAGE_HEADER_MESSAGE_TYPE));
			final String correlationId = checkNotNull(message.getJMSCorrelationID());

			final byte[] messageBody = message.getBody(byte[].class);

			@SuppressWarnings("unchecked")
			final Configuration<T, U> configuration = (Configuration<T, U>) getConfiguration(messageType);

			final Context context = configuration.context();
			final U payload = configuration.responseDeserializer().apply(messageBody);
			final ResponseMessageData responseMessageData = configuration.responseMessageDataExtractor().apply(payload);
			final BiConsumer<String, U> responseHandler = configuration.ResponseHandler();
			final boolean aggregateResults = configuration.aggregateResponseResults();
			final String contextId = responseMessageData.contextId();

			commandFacade.saveResponse(messageBody, correlationId, contextId, context, responseMessageData.nodeId());

			if (aggregateResults) {
				aggregatorService.notifyResponseReceived(correlationId, contextId, payload, responseHandler);
			} else {
				LOGGER.info("response received. [contextId: {}, correlationId: {}]", contextId, correlationId);
				responseHandler.accept(correlationId, payload);
			}
		} catch (final Exception e) {
			LOGGER.error("Unable to consume message.", e);
			throw e;
		}
	}

	private Configuration<?, ?> getConfiguration(final String responseMessageType) {
		final Class<?> messageClass;
		try {
			messageClass = Class.forName(responseMessageType);
		} catch (final ClassNotFoundException e) {
			throw new IllegalArgumentException(
					String.format("The given request message type is unknown. [responseMessageType: %s]", responseMessageType), e);
		}

		return configurations.stream()
				.filter(c -> messageClass.equals(c.responseMessageType()))
				.collect(MoreCollectors.onlyElement());
	}

	public record Configuration<T, U>(
			Context context,
			Class<T> requestMessageType,
			Function<T, String> requestContextIdGenerator,
			boolean broadcastRequest,
			Class<U> responseMessageType,
			Function<U, ResponseMessageData> responseMessageDataExtractor,
			BiConsumer<String, U> ResponseHandler,
			Function<byte[], U> responseDeserializer,
			boolean aggregateResponseResults) {
	}

	public record ResponseMessageData(String electionEventId, Integer nodeId, String contextId) {
		public ResponseMessageData {
			validateUUID(electionEventId);
			checkNotNull(nodeId);
			checkState(NODE_IDS.contains(nodeId), "The nodeId does not correspond to a valid one. [nodeId: %s].", nodeId);
			checkNotNull(contextId);
		}
	}
}


