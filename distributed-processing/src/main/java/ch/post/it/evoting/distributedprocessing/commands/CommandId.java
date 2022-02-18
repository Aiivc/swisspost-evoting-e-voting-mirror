/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.distributedprocessing.commands;

import java.io.Serializable;
import java.util.Objects;

public class CommandId implements Serializable {

	private String contextId;
	private String context;
	private String correlationId;
	private Integer nodeId;

	public CommandId(final String contextId, final String context, final String correlationId, final Integer nodeId) {
		this.contextId = contextId;
		this.context = context;
		this.correlationId = correlationId;
		this.nodeId = nodeId;
	}

	public CommandId() {
		// Used by the builder.
	}

	public CommandId createCommandId() {
		return new CommandId(contextId, context, correlationId, nodeId);
	}

	public String getContextId() {
		return contextId;
	}

	public CommandId setContextId(String contextId) {
		this.contextId = contextId;
		return this;
	}

	public String getCorrelationId() {
		return correlationId;
	}

	public CommandId setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
		return this;
	}

	public Integer getNodeId() {
		return nodeId;
	}

	public CommandId setNodeId(Integer nodeId) {
		this.nodeId = nodeId;
		return this;
	}

	public String getContext() {
		return context;
	}

	public CommandId setContext(String context) {
		this.context = context;
		return this;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final CommandId commandId = (CommandId) o;
		return Objects.equals(contextId, commandId.contextId) && Objects.equals(context, commandId.context)
				&& Objects.equals(correlationId, commandId.correlationId) && Objects.equals(nodeId, commandId.nodeId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(contextId, context, correlationId, nodeId);
	}

	@Override
	public String toString() {
		return "MessageId{" +
				"contextId='" + contextId + '\'' +
				", context='" + context + '\'' +
				", correlationId='" + correlationId + '\'' +
				", nodeId=" + nodeId +
				'}';
	}
}
