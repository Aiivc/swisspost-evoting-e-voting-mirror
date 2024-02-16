/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver;

import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_MESSAGE_TYPE;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import jakarta.annotation.PostConstruct;
import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import ch.post.it.evoting.votingserver.messaging.InProgressMessageService;

/**
 * Helper class to test broadcasting to CCs.
 */
@Service
public class BroadcastIntegrationTestService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BroadcastIntegrationTestService.class);
	private final LinkedBlockingQueue<String> correlationQueue = new LinkedBlockingQueue<>(20);
	private final Cache<String, HashMap<Integer, byte[]>> correlationCache = Caffeine.newBuilder().expireAfterWrite(120, TimeUnit.SECONDS)
			.maximumSize(100)
			.build();
	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private JmsTemplate jmsTemplate;

	@SpyBean
	private InProgressMessageService inProgressMessageService;

	@PostConstruct
	public void initialize() {
		doAnswer(invocation -> {
			final Object[] args = invocation.getArguments();
			final String correlationId = (String) args[0];
			final int nodeId = (int) args[1];

			invocation.callRealMethod();
			notifyRequestEvent(correlationId, nodeId);
			return null;
		}).when(inProgressMessageService).storeRequest(Mockito.anyString(), Mockito.anyInt());

		doAnswer(invocation -> {
			final Object[] args = invocation.getArguments();
			final String correlationId = (String) args[0];
			final int nodeId = (int) args[1];
			final byte[] payload = (byte[]) args[2];

			invocation.callRealMethod();
			notifyResponseEvent(correlationId, nodeId, payload);
			return null;
		}).when(inProgressMessageService).storeResponse(anyString(), anyInt(), any());
	}

	private void notifyRequestEvent(final String correlationId, final int nodeId) {
		checkNotNull(correlationId);
		checkArgument(NODE_IDS.contains(nodeId));

		if (correlationCache.getIfPresent(correlationId) == null) {
			correlationCache.put(correlationId, new HashMap<>());
			correlationQueue.offer(correlationId);
		}
	}

	private void notifyResponseEvent(final String correlationId, final int nodeId, final byte[] payload) {
		checkNotNull(correlationId);
		checkArgument(NODE_IDS.contains(nodeId));
		checkNotNull(payload);

		final HashMap<Integer, byte[]> nodeResponses = checkNotNull(correlationCache.getIfPresent(correlationId));
		nodeResponses.put(nodeId, payload);
		correlationCache.put(correlationId, nodeResponses);
	}

	public String waitForNextCorrelationId() throws InterruptedException {
		return correlationQueue.poll(120, TimeUnit.SECONDS);
	}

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

	public <T> List<T> getResponsePayloads(final String correlationId, final Class<T> clazz) {

		final HashMap<Integer, byte[]> nodeResponses = checkNotNull(correlationCache.getIfPresent(correlationId));
		return nodeResponses.values().stream().map(val -> {
			try {
				return objectMapper.readValue(val, clazz);
			} catch (final IOException e) {
				throw new UncheckedIOException(e);
			}
		}).toList();
	}

	/**
	 * Wait with timeout for broadcast response to have been saved
	 */
	public void awaitBroadcastResponseSaved(final String correlationId, final long timeout, final TimeUnit unit) {
		await().atMost(timeout, unit)
				.until(() -> {
					final HashMap<Integer, byte[]> nodeResponses = checkNotNull(correlationCache.getIfPresent(correlationId));
					return nodeResponses.keySet().size() == NODE_IDS.size();
				});
	}

	/**
	 * Wait with timeout for broadcast request to have been saved
	 */
	public void awaitBroadcastRequestsSaved(final String correlationId, final long timeout, final TimeUnit unit) {
		await().atMost(timeout, unit)
				.until(() -> correlationCache.getIfPresent(correlationId) != null);
	}
}
