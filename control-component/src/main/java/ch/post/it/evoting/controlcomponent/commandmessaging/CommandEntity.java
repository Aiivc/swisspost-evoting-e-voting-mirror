/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.commandmessaging;

import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.domain.converters.ImmutableByteArrayConverter;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;

@Entity
@IdClass(CommandId.class)
@Table(name = "command")
public class CommandEntity {

	@Id
	private String contextId;

	@Id
	private String context;

	@Id
	private String correlationId;

	@Id
	private Integer nodeId;

	@Convert(converter = ImmutableByteArrayConverter.class)
	private ImmutableByteArray requestPayload;

	private LocalDateTime requestDateTime;

	@Convert(converter = ImmutableByteArrayConverter.class)
	private ImmutableByteArray responsePayload;

	private LocalDateTime responseDateTime;

	@Version
	private Long changeControlId;

	private CommandEntity(final Builder builder) {
		this.contextId = builder.contextId;
		this.context = builder.context;
		this.correlationId = builder.correlationId;
		this.nodeId = builder.nodeId;
		this.requestPayload = builder.requestPayload;
		this.requestDateTime = Objects.nonNull(builder.requestDateTime) ? builder.requestDateTime : LocalDateTimeUtils.now();
		this.responsePayload = builder.responsePayload;
		this.responseDateTime = builder.responseDateTime;
	}

	protected CommandEntity() {
	}

	public String getContextId() {
		return contextId;
	}

	public String getContext() {
		return context;
	}

	public String getCorrelationId() {
		return correlationId;
	}

	public Integer getNodeId() {
		return nodeId;
	}

	public LocalDateTime getRequestDateTime() {
		return requestDateTime;
	}

	public ImmutableByteArray getRequestPayload() {
		return requestPayload;
	}

	public ImmutableByteArray getResponsePayload() {
		return responsePayload;
	}

	public void setResponsePayload(final ImmutableByteArray responsePayload) {
		this.responsePayload = responsePayload;
	}

	public LocalDateTime getResponseDateTime() {
		return responseDateTime;
	}

	public void setResponseDateTime(final LocalDateTime responseDateTime) {
		this.responseDateTime = responseDateTime;
	}

	public Long getChangeControlId() {
		return changeControlId;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {
		private String contextId;
		private String context;
		private String correlationId;
		private Integer nodeId;
		private ImmutableByteArray requestPayload;
		private LocalDateTime requestDateTime;
		private ImmutableByteArray responsePayload;
		private LocalDateTime responseDateTime;

		private Builder() {
			// Do nothing
		}

		public Builder commandId(final CommandId value) {
			this.contextId = value.getContextId();
			this.context = value.getContext();
			this.correlationId = value.getCorrelationId();
			this.nodeId = value.getNodeId();
			return this;
		}

		public Builder requestPayload(final ImmutableByteArray requestPayload) {
			this.requestPayload = requestPayload;
			return this;
		}

		public Builder requestDateTime(final LocalDateTime requestDateTime) {
			this.requestDateTime = requestDateTime;
			return this;
		}

		public Builder responsePayload(final ImmutableByteArray responsePayload) {
			this.responsePayload = responsePayload;
			return this;
		}

		public Builder responseDateTime(final LocalDateTime responseDateTime) {
			this.responseDateTime = responseDateTime;
			return this;
		}

		public CommandEntity build() {
			checkNotNull(contextId);
			checkNotNull(context);
			checkNotNull(correlationId);
			checkNotNull(nodeId);
			return new CommandEntity(this);
		}
	}
}
