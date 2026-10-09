/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Represents a post-task to be executed by the {@link WorkflowStepRunner}. The post-task's goal is to perform finalization work after finishing to
 * execute the {@link WorkflowTask}(s).
 */
public final class PostWorkflowTask {

	private final Runnable postTask;

	/**
	 * Constructs a post-task with the given runnable.
	 *
	 * @param postTask the post-task to execute.
	 * @throws NullPointerException if the post-task is null.
	 */
	public PostWorkflowTask(final Runnable postTask) {
		checkNotNull(postTask);
		this.postTask = postTask;
	}

	/**
	 * Executes the post-task.
	 */
	public void run() {
		postTask.run();
	}

}
