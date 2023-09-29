/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.exceptions;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.exceptions.ExceptionPayload;
import ch.post.it.evoting.votingserver.orchestrator.aggregator.AggregatorService;

@Component
public class ExceptionsConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionsConsumer.class);

	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;

	public ExceptionsConsumer(final ObjectMapper objectMapper,
			final AggregatorService aggregatorService) {
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
	}

	@RabbitListener(queues = "#{queueNameResolver.get(\"EXCEPTIONS_PATTERN\")}")
	public void consumer(final Message message) {

		checkNotNull(message);
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId);

		aggregatorService.notifyExceptionOccurred(correlationId);

		final byte[] encodedResponse = message.getBody();
		final ExceptionPayload exceptionPayload;
		try {
			exceptionPayload = objectMapper.readValue(encodedResponse, ExceptionPayload.class);
			LOGGER.warn("Received exception. [correlationId: {}, nodeId: {}]", correlationId, exceptionPayload.nodeId(),
					exceptionPayload.throwable());
		} catch (final IOException e) {
			LOGGER.error("Received exception. Could not deserialize exception payload. [correlationId: {}]", correlationId, e);
		}
	}
}