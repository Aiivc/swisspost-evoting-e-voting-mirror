/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.domain.SharedQueue;

@Component("queueNameResolver")
public class QueueNameResolver {

	public String[] get(final String name) {
		return NODE_IDS.stream()
				.map(nodeId -> String.format("%s%s", SharedQueue.fromName(name), nodeId))
				.toArray(String[]::new);
	}
}
