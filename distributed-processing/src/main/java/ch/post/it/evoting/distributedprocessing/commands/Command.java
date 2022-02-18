/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.distributedprocessing.commands;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Version;

@Entity
@IdClass(CommandId.class)
public class Command {

	@Id
	private String contextId;

	@Id
	private String context;

	@Id
	private String correlationId;

	@Id
	private Integer nodeId;

	private byte[] requestPayload;

	private LocalDateTime requestDateTime;

	private byte[] responsePayload;

	private LocalDateTime responseDateTime;

	@Version
	private Long changeControlId;

	public Command(String contextId, String context, String correlationId, Integer nodeId, byte[] requestPayload) {
		this.contextId = contextId;
		this.context = context;
		this.correlationId = correlationId;
		this.nodeId = nodeId;
		this.requestPayload = requestPayload;
		this.requestDateTime = LocalDateTime.now();
	}

	public Command() {
	}

	public byte[] getResponsePayload() {
		return responsePayload;
	}

	public LocalDateTime getRequestDateTime() {
		return requestDateTime;
	}

	public LocalDateTime getResponseDateTime() {
		return responseDateTime;
	}

	public void setResponsePayload(byte[] responsePayload) {
		this.responsePayload = responsePayload;
	}

	public Command setContextId(String contextId) {
		this.contextId = contextId;
		return this;
	}

	public Command setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
		return this;
	}

	public Command setNodeId(Integer nodeId) {
		this.nodeId = nodeId;
		return this;
	}

	public Command setContext(String context) {
		this.context = context;
		return this;
	}

	public Command setRequestDateTime(LocalDateTime requestDateTime) {
		this.requestDateTime = requestDateTime;
		return this;
	}

	public void setResponseDateTime(LocalDateTime responseReceivedDateTime) {
		this.responseDateTime = responseReceivedDateTime;
	}

	public Command createCommand() {
		return new Command(contextId, context, correlationId, nodeId, requestPayload);
	}

	public byte[] getRequestPayload() {
		return requestPayload;
	}

	public Command setRequestPayload(byte[] request) {
		this.requestPayload = request;
		return this;
	}
}
