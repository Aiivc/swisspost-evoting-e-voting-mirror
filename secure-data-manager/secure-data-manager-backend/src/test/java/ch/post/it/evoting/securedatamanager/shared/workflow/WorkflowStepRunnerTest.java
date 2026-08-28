/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.util.concurrent.MoreExecutors;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@DisplayName("WorkflowStepRunner")
class WorkflowStepRunnerTest {

	private static WorkflowService workflowService;
	private static TaskProgressService taskProgressService;
	private static WorkflowExceptionHandler workflowExceptionHandler;
	private static WorkflowStepRunner workflowStepRunner;

	@BeforeAll
	static void setUpAll() {
		workflowService = mock(WorkflowService.class);
		taskProgressService = mock(TaskProgressService.class);
		workflowExceptionHandler = mock(WorkflowExceptionHandler.class);

		// A direct executor runs the tasks synchronously in the calling thread, so the whole workflow completes before run returns.
		final ExecutorService directExecutorService = MoreExecutors.newDirectExecutorService();
		workflowStepRunner = new WorkflowStepRunner(workflowService, taskProgressService, directExecutorService, directExecutorService,
				workflowExceptionHandler);
	}

	@Nested
	@DisplayName("run")
	class RunTest {

		private PreWorkflowTask<Void> successfulPreWorkflowTask;

		@BeforeEach
		void setUp() {
			reset(workflowService, taskProgressService, workflowExceptionHandler);
			successfulPreWorkflowTask = new PreWorkflowTask<>(() -> null);
		}

		@Test
		@DisplayName("with null parameters throws NullPointerException")
		void nullParams() {
			final ImmutableList<WorkflowTask> workflowTasks = ImmutableList.of(new WorkflowTask(() -> {}, () -> {}, _ -> {}));

			assertThrows(NullPointerException.class, () -> workflowStepRunner.run(null, successfulPreWorkflowTask, workflowTasks));
			assertThrows(NullPointerException.class, () -> workflowStepRunner.run(WorkflowStep.PRE_COMPUTE, null, workflowTasks));
			assertThrows(NullPointerException.class,
					() -> workflowStepRunner.run(WorkflowStep.PRE_COMPUTE, successfulPreWorkflowTask, (ImmutableList<WorkflowTask>) null));
		}

		@Test
		@DisplayName("runs the workflow tasks and notifies completion when everything succeeds")
		void notifiesCompletionOnSuccess() {
			final AtomicBoolean taskExecuted = new AtomicBoolean(false);
			final WorkflowTask workflowTask = new WorkflowTask(() -> taskExecuted.set(true), () -> {}, _ -> {});

			workflowStepRunner.run(WorkflowStep.PRE_COMPUTE, successfulPreWorkflowTask, ImmutableList.of(workflowTask));

			assertTrue(taskExecuted.get());
			verify(workflowService).notifyComplete(WorkflowStep.PRE_COMPUTE);
		}

		@Test
		@DisplayName("invokes the workflow task failure action and notifies error when a workflow task fails")
		void notifiesErrorOnWorkflowTaskFailure() {
			final AtomicBoolean failureActionInvoked = new AtomicBoolean(false);
			final WorkflowTask workflowTask = new WorkflowTask(() -> {
				throw new IllegalStateException("workflow task failed");
			}, () -> {}, _ -> failureActionInvoked.set(true));

			workflowStepRunner.run(WorkflowStep.PRE_COMPUTE, successfulPreWorkflowTask, ImmutableList.of(workflowTask));

			assertTrue(failureActionInvoked.get());
			verify(workflowService).notifyError(eq(WorkflowStep.PRE_COMPUTE), any());
		}

		@Test
		@DisplayName("invokes the pre-workflow task failure action when the pre-workflow task fails")
		void invokesPreWorkflowTaskFailureAction() {
			final AtomicBoolean failureActionInvoked = new AtomicBoolean(false);
			final PreWorkflowTask<Void> failingPreWorkflowTask = new PreWorkflowTask<>(() -> {
				throw new IllegalStateException("pre-workflow task failed");
			}, _ -> failureActionInvoked.set(true));
			final WorkflowTask workflowTask = new WorkflowTask(() -> {}, () -> {}, _ -> {});

			workflowStepRunner.run(WorkflowStep.PRE_COMPUTE, failingPreWorkflowTask, ImmutableList.of(workflowTask));

			assertTrue(failureActionInvoked.get());
		}
	}
}
