/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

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
	private final WorkflowExceptionHandler workflowExceptionHandler;

	public WorkflowCompletableFutureRunner(
			final WorkflowService workflowService,
			final ExecutorService executorService,
			final WorkflowExceptionHandler workflowExceptionHandler) {
		this.workflowService = workflowService;
		this.executorService = executorService;
		this.workflowExceptionHandler = workflowExceptionHandler;
	}

	public void run(final WorkflowStep workflowStep, final Runnable runnable) {
		checkNotNull(workflowStep);
		checkNotNull(runnable);

		LOGGER.debug("Starting the workflow step [{}]...", workflowStep.name());

		workflowService.notifyInProgress(workflowStep);

		CompletableFuture
				.runAsync(runnable, executorService)
				.thenRun(() -> {
					workflowService.notifyComplete(workflowStep);
					LOGGER.info("The workflow step [{}] has been successfully processed.", workflowStep.name());
				})
				.exceptionally(throwable -> {
					final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(workflowStep, throwable);
					workflowService.notifyError(workflowStep, exceptionCode);
					LOGGER.error(String.format("The workflow step [%s] has failed.", workflowStep.name()), throwable);
					throw new IllegalStateException(String.format("The workflow step [%s] failed.", workflowStep.name()), throwable);
				});
	}

}
