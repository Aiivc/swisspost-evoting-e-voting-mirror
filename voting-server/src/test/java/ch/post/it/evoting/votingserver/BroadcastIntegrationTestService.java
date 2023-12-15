/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver;

import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_MESSAGE_TYPE;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkState;
import static org.awaitility.Awaitility.await;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.Command;
import ch.post.it.evoting.commandmessaging.CommandId;
import ch.post.it.evoting.commandmessaging.CommandRepository;
import ch.post.it.evoting.commandmessaging.CommandService;
import ch.post.it.evoting.commandmessaging.Context;

/**
 * Helper class to test broadcasting to CCs.
 */
@Service
public class BroadcastIntegrationTestService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BroadcastIntegrationTestService.class);

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private CommandService commandService;

	@Autowired
	private CommandRepository commandRepository;

	@Autowired
	private JmsTemplate jmsTemplate;

	/**
	 * Simulate CCs message consumer.
	 *
	 * @param requestQueuePattern  queue on which the simulated CCs should listen.
	 * @param responseQueuePattern queue on which the simulated CCs should respond.
	 * @param responsePayload      function of nodeId to response payload to create the response to be sent on the response queue.
	 */
	public void respondWith(final String requestQueuePattern, final String responseQueuePattern, final Function<Integer, Object> responsePayload) {
		NODE_IDS.forEach((nodeId) -> {
			final String responseQueue = responseQueuePattern.endsWith(".") ? responseQueuePattern + nodeId : responseQueuePattern;
			respondWithForGivenNodeId(requestQueuePattern + nodeId, responseQueue, responsePayload, nodeId);
		});
	}

	public void respondWithForGivenNodeId(final String requestQueue, final String responseQueue, final Function<Integer, Object> responsePayload,
			final Integer nodeId) {

		final Message requestMessage = jmsTemplate.receive(requestQueue);
		assert requestMessage != null;
		LOGGER.info("Received request [queue: {}, nodeId: {}]", requestQueue, nodeId);

		final Object payload = responsePayload.apply(nodeId);

		try {
			final byte[] payloadBytes = objectMapper.writeValueAsBytes(payload);
			final String payloadClass = payload.getClass().getName();
			final String correlationId = requestMessage.getJMSCorrelationID();

			jmsTemplate.convertAndSend(responseQueue, payloadBytes, jmsMessage -> {
				jmsMessage.setJMSCorrelationID(correlationId);
				jmsMessage.setStringProperty(MESSAGE_HEADER_MESSAGE_TYPE, payloadClass);
				return jmsMessage;
			});

			LOGGER.info("Sent response [queue: {}, nodeId: {}, messageType : {}, correlationId : {}]", responseQueue, nodeId, payloadClass,
					correlationId);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(e);
		} catch (final JMSException e) {
			throw new RuntimeException(e);
		}
	}

	public <T> List<T> getResponsePayloads(final Context context, final String contextId, final Class<T> clazz) {
		final List<T> result = new LinkedList<>();
		NODE_IDS.forEach(nodeId -> {
			final CommandId commandId = CommandId.builder().contextId(contextId).context(context.toString()).nodeId(nodeId).build();
			final List<Command> requests = commandService.findSemanticallyIdenticalCommand(commandId);
			checkState(requests.size() <= 1, "Another request was sent simultaneously, cannot differentiate the request specific "
					+ "to this test. We should make sure that IT tests on real queues don't run in parallel. ");
			if (requests.size() == 1 && requests.get(0).getResponsePayload() != null) {
				try {
					result.add(objectMapper.readValue(requests.get(0).getResponsePayload(), clazz));
				} catch (final IOException e) {
					throw new UncheckedIOException(e);
				}
			}

		});
		return result;
	}

	/**
	 * Wait with timeout for broadcast response to have been saved
	 */
	public void awaitBroadcastResponseSaved(final Context context, final String contextId, final long timeout, final TimeUnit unit) {
		await().atMost(timeout, unit)
				.until(() -> NODE_IDS.stream().allMatch(nodeId -> responseSaved(context, contextId, nodeId)));
	}

	private boolean responseSaved(final Context context, final String contextId, final int nodeId) {
		final CommandId command = CommandId.builder().contextId(contextId).context(context.toString()).nodeId(nodeId).build();
		final List<Command> requests = commandService.findSemanticallyIdenticalCommand(command);
		checkState(requests.size() <= 1, "Another request was sent simultaneously, cannot differentiate the request specific "
				+ "to this test. We should make sure that IT tests on real queues don't run in parallel. ");
		final boolean requestFound = requests.size() == 1;
		LOGGER.debug("Request found?: {} [Context: {}, contextId:{}, nodeId:{}]", requestFound, context, contextId, nodeId);
		return requestFound && requests.get(0).getResponsePayload() != null;
	}

	/**
	 * Wait with timeout for broadcast request to have been saved
	 */
	public void awaitBroadcastRequestsSaved(final Context context, final String contextId, final long timeout, final TimeUnit unit) {
		await().atMost(timeout, unit)
				.until(() -> NODE_IDS.stream().allMatch(nodeId -> requestSaved(context, contextId, nodeId)));
	}

	private boolean requestSaved(final Context context, final String contextId, final int nodeId) {
		final CommandId command = CommandId.builder().contextId(contextId).context(context.toString()).nodeId(nodeId).build();
		final List<Command> requests = commandService.findSemanticallyIdenticalCommand(command);
		checkState(requests.size() <= 1, "Another request was sent simultaneously, cannot differentiate the request specific "
				+ "to this test. We should make sure that IT tests on real queues don't run in parallel. ");
		final boolean requestFound = requests.size() == 1;
		LOGGER.debug("Request found?: {} [Context: {}, contextId:{}, nodeId:{}]", requestFound, context, contextId, nodeId);
		return requestFound;
	}

	public void cleanUpOrchestrator() {
		commandRepository.deleteAll();
	}
}
