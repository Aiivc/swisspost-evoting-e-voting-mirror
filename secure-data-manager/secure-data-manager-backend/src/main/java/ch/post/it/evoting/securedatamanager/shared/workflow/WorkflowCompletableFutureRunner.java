/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.COMPLETE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WorkflowCompletableFutureRunner {
	private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowCompletableFutureRunner.class);

	private final WorkflowService workflowService;
	private final ExecutorService executorService;

	public WorkflowCompletableFutureRunner(
			final WorkflowService workflowService,
			final ExecutorService executorService) {
		this.workflowService = workflowService;
		this.executorService = executorService;
	}

	public void run(final WorkflowStep workflowStep, final Runnable runnable) {
		checkNotNull(workflowStep);
		checkNotNull(runnable);

		LOGGER.debug("Starting the workflow step [{}]...", workflowStep.name());

		workflowService.notify(workflowStep, IN_PROGRESS);

		CompletableFuture
				.runAsync(runnable, executorService)
				.thenRun(() -> {
					workflowService.notify(workflowStep, COMPLETE);
					LOGGER.info("The workflow step [{}] has been successfully processed.", workflowStep.name());
				})
				.exceptionally(throwable -> {
					workflowService.notify(workflowStep, ERROR);
					LOGGER.error(String.format("The workflow step [%s] has failed.", workflowStep.name()), throwable);
					throw new IllegalStateException(String.format("The workflow step [%s] failed.", workflowStep.name()), throwable);
				});
	}

}
