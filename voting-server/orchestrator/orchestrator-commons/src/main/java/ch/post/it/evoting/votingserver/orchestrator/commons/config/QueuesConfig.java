/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.commons.config;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.votingserver.commons.messaging.Destination;
import ch.post.it.evoting.votingserver.commons.messaging.Queue;

// This Sonar's rule declares that 'Mutable fields should not be "public static"'.
// Public static fields declared in this class are instantiated here and are not modified elsewhere so they are effectively final.
// Therefore, we choose to suppress this rule.
@SuppressWarnings("squid:S2386")
public final class QueuesConfig {

	public static final Queue[] GENERATION_CONTRIBUTIONS_REQ_QUEUES;
	public static final Queue[] GENERATION_CONTRIBUTIONS_RES_QUEUES;

	private static final String CC_QUEUE_NAMES_PROPERTY = "CC_QUEUE_NAMES";
	private static final String GENERATION_COMPUTATION = "cg-comp";
	private static final String REQUEST_QUEUE = "req";
	private static final String RESPONSE_QUEUE = "res";

	static {
		String ccQueueNames = System.getenv(CC_QUEUE_NAMES_PROPERTY);
		if (ccQueueNames != null) {
			try {
				ObjectMapper mapper = new ObjectMapper();
				JsonNode jsonNode = mapper.readTree(ccQueueNames);

				Comparator<Queue> comparator = Comparator.comparing(Destination::name);

				SortedSet<Queue> generationComputeContributionsRequestQueues = new TreeSet<>(comparator);
				SortedSet<Queue> generationComputeContributionsResponseQueues = new TreeSet<>(comparator);

				for (JsonNode nodeField : iteratorToIterable(jsonNode.elements())) {
					for (Map.Entry<String, JsonNode> action : iteratorToIterable(nodeField.fields())) {
						if (GENERATION_COMPUTATION.equals(action.getKey())) {
							generationComputeContributionsRequestQueues.add(getRequestQueue(action.getValue()));
							generationComputeContributionsResponseQueues.add(getResponseQueue(action.getValue()));
						} else {
							throw new IllegalArgumentException(
									String.format("Unknown action %s found when parsing %s property", action.getKey(), CC_QUEUE_NAMES_PROPERTY));
						}
					}
				}

				GENERATION_CONTRIBUTIONS_REQ_QUEUES = generationComputeContributionsRequestQueues.toArray(new Queue[0]);
				GENERATION_CONTRIBUTIONS_RES_QUEUES = generationComputeContributionsResponseQueues.toArray(new Queue[0]);
			} catch (NullPointerException | JsonProcessingException e) {
				throw new IllegalArgumentException(String.format("Error parsing %s property", CC_QUEUE_NAMES_PROPERTY), e);
			}
		} else {
			throw new IllegalArgumentException(String.format("System property %s is missing", CC_QUEUE_NAMES_PROPERTY));
		}
	}

	private QueuesConfig() {
	}

	private static Queue getRequestQueue(JsonNode action) {
		return getQueue(action, REQUEST_QUEUE);
	}

	private static Queue getResponseQueue(JsonNode action) {
		return getQueue(action, RESPONSE_QUEUE);
	}

	private static Queue getQueue(JsonNode action, String type) {
		return new Queue(action.get(type).asText());
	}

	private static <T> Iterable<T> iteratorToIterable(Iterator<T> iterator) {
		return () -> iterator;
	}
}
