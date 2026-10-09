/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"step", "startTimestamp", "endTimestamp", "status", "contextId", "exceptionCode", "optional"})
public record WorkflowState(WorkflowStep step, Instant startTimestamp, Instant endTimestamp, WorkflowStatus status, String contextId,
							WorkflowExceptionCode exceptionCode, boolean optional) {
}
