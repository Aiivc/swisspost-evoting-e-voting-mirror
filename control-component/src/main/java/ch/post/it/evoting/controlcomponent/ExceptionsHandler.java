/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import static ch.post.it.evoting.controlcomponent.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.EXCEPTIONS_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.api.RabbitListenerErrorHandler;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.exceptions.ExceptionPayload;

@Component
public class ExceptionsHandler implements RabbitListenerErrorHandler {

	public static final Logger LOGGER = LoggerFactory.getLogger(ExceptionsHandler.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;

	@Value("${nodeID}")
	private int nodeId;

	public ExceptionsHandler(final ObjectMapper objectMapper, final RabbitTemplate rabbitTemplate) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
	}

	/**
	 * Sends to the exception queue a {@link Message} with a new correlation id and {@link ExceptionPayload}.
	 */
	@Override
	public Object handleError(final Message amqpMessage, final org.springframework.messaging.Message<?> message,
			final ListenerExecutionFailedException exception) {
		checkNotNull(amqpMessage);
		checkNotNull(message);
		checkNotNull(exception);

		final String correlationId = amqpMessage.getMessageProperties().getCorrelationId();
		final ExceptionPayload exceptionPayload = new ExceptionPayload(correlationId, nodeId, exception.getCause());
		byte[] payloadBytes;
		try {
			payloadBytes = objectMapper.writeValueAsBytes(exceptionPayload);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(
					String.format("Error serializing the exception payload. [nodeId: %s, correlationId: %s]", nodeId, correlationId));
		}

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		final String exceptionsQueue = String.format("%s%s", EXCEPTIONS_PATTERN, nodeId);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, exceptionsQueue, responseMessage);

		LOGGER.error("Error occurred processing the task. [nodeId: {}, correlationId: {}]", nodeId, correlationId,
				exception.getCause());
		return null;
	}
}
