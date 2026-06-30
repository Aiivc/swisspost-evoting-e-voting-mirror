/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe tracker for monitoring the progress of a workflow step. Tracks the number of completed items against a known total, and provides an
 * estimated time remaining based on linear extrapolation from elapsed time.
 */
public class TaskProgressTracker {

	private final int totalItems;
	private final long startTimeMillis;
	private final AtomicInteger completedItems;

	TaskProgressTracker(final int totalItems) {
		checkArgument(totalItems > 0, "Total items must be positive. [totalItems: %s]", totalItems);

		this.totalItems = totalItems;
		this.startTimeMillis = System.currentTimeMillis();
		this.completedItems = new AtomicInteger(0);
	}

	/**
	 * Increments the number of completed items by one.
	 */
	public void incrementCompleted() {
		completedItems.incrementAndGet();
	}

	/**
	 * Returns a snapshot of the current progress.
	 */
	public TaskProgressState getProgress() {
		final int completed = completedItems.get();
		final int percentComplete = (completed * 100) / totalItems;

		final long estimatedRemainingMillis;
		if (completed > 0) {
			final long elapsedMillis = System.currentTimeMillis() - startTimeMillis;
			estimatedRemainingMillis = (elapsedMillis * (totalItems - completed)) / completed;
		} else {
			estimatedRemainingMillis = -1;
		}

		return new TaskProgressState(percentComplete, estimatedRemainingMillis, completed, totalItems);
	}

}
