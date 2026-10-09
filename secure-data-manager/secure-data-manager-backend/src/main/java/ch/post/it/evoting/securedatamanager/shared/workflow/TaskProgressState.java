/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Progress information for a workflow step's task.
 *
 * @param percentComplete         the percentage of items completed (0-100).
 * @param estimatedRemainingMillis the estimated time remaining in milliseconds, or -1 if not yet estimable.
 * @param completedItems          the number of items already completed.
 * @param totalItems              the total number of items to process.
 */
@JsonPropertyOrder({"percentComplete", "estimatedRemainingMillis", "completedItems", "totalItems"})
public record TaskProgressState(int percentComplete, long estimatedRemainingMillis, int completedItems, int totalItems) {
}
