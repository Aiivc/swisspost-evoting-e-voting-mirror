/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Consumer;

/**
 * Represents a task to be executed by the {@link WorkflowStepRunner}. The task is composed of the actual task to be run, an action to be executed in
 * case of success ({@code successAction}) and an action to be executed in case of failure ({@code failureAction}).
 * <p>
 * The {@code subtaskCount} indicates how many units of work this task represents for progress tracking. It defaults to {@code 1}, meaning the task
 * counts as a single unit that completes atomically. Tasks with a higher subtask count are expected to report fine-grained progress by calling
 * {@link TaskProgressService#incrementProgress(WorkflowStep)} for each subtask completed.
 *
 * @param runnableTask  the actual work to be performed.
 * @param successAction the action to be executed in case of success.
 * @param failureAction the action to be executed in case of failure.
 * @param subtaskCount  the number of subtasks for progress tracking. Must be positive.
 */
public record WorkflowTask(Runnable runnableTask, Runnable successAction, Consumer<Throwable> failureAction, int subtaskCount) {

	/**
	 * Constructs a new workflow task with the given subtask count.
	 *
	 * @param runnableTask  the actual work to be performed. Must be non-null.
	 * @param successAction the action to be executed in case of success. Must be non-null.
	 * @param failureAction the action to be executed in case of failure. Must be non-null.
	 * @param subtaskCount  the number of subtasks for progress tracking. Must be positive.
	 * @throws NullPointerException     if any of the object parameters is null.
	 * @throws IllegalArgumentException if subtaskCount is not positive.
	 */
	public WorkflowTask {
		checkNotNull(runnableTask);
		checkNotNull(successAction);
		checkNotNull(failureAction);
		checkArgument(subtaskCount > 0, "Subtask count must be positive. [subtaskCount: %s]", subtaskCount);
	}

	/**
	 * Constructs a new workflow task with a default subtask count of 1.
	 *
	 * @param runnableTask  the actual work to be performed. Must be non-null.
	 * @param successAction the action to be executed in case of success. Must be non-null.
	 * @param failureAction the action to be executed in case of failure. Must be non-null.
	 * @throws NullPointerException if any of the parameters is null.
	 */
	public WorkflowTask(final Runnable runnableTask, final Runnable successAction, final Consumer<Throwable> failureAction) {
		this(runnableTask, successAction, failureAction, 1);
	}

}
