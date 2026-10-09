/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@DisplayName("TaskProgressService")
class TaskProgressServiceTest {

	private static ScheduledExecutorService scheduler;
	private static ScheduledFuture<?> scheduledFuture;
	private static TaskProgressService taskProgressService;

	@BeforeAll
	static void setUpAll() {
		scheduler = mock(ScheduledExecutorService.class);
		scheduledFuture = mock(ScheduledFuture.class);
		taskProgressService = new TaskProgressService(scheduler);
	}

	@Nested
	@DisplayName("subscribe")
	class SubscribeTest {

		@BeforeEach
		void setUp() {
			reset(scheduler, scheduledFuture);
			doReturn(scheduledFuture).when(scheduler).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());
		}

		@Test
		@DisplayName("returns a distinct emitter each time the same step is subscribed")
		void subscribeReturnsDistinctEmitterOnResubscribe() {
			final WorkflowStep step = WorkflowStep.PRE_COMPUTE;

			final SseEmitter first = taskProgressService.subscribe(step);
			final SseEmitter second = taskProgressService.subscribe(step);

			assertNotSame(first, second);
		}

		@Test
		@DisplayName("repaints the current progress on the new emitter after a resubscribe")
		void resubscribeRepaintsCurrentProgressOnNewEmitter() throws IOException {
			final WorkflowStep step = WorkflowStep.COMPUTE;

			try (final MockedConstruction<SseEmitter> emitters = mockConstruction(SseEmitter.class)) {
				final AtomicReference<Runnable> pushTask = new AtomicReference<>();
				doAnswer(invocation -> {
					pushTask.set(invocation.getArgument(0));
					return scheduledFuture;
				}).when(scheduler).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());

				taskProgressService.subscribe(step);
				taskProgressService.startTracking(step, 2);
				taskProgressService.incrementProgress(step);
				pushTask.get().run();

				taskProgressService.subscribe(step);
				pushTask.get().run();

				assertEquals(2, emitters.constructed().size());
				final ArgumentCaptor<TaskProgressState> stateCaptor = ArgumentCaptor.forClass(TaskProgressState.class);
				verify(emitters.constructed().get(1)).send(stateCaptor.capture());
				assertEquals(1, stateCaptor.getValue().completedItems());
				assertEquals(2, stateCaptor.getValue().totalItems());
				assertEquals(50, stateCaptor.getValue().percentComplete());
			}
		}
	}

	@Nested
	@DisplayName("stopTracking")
	class StopTrackingTest {

		@BeforeEach
		void setUp() {
			reset(scheduler, scheduledFuture);
			doReturn(scheduledFuture).when(scheduler).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());
		}

		@Test
		@DisplayName("does not throw when the current progress stream is already closed")
		void stopTrackingDoesNotThrowWhenCurrentStreamClosed() {
			final WorkflowStep step = WorkflowStep.DECRYPT;

			final SseEmitter emitter = taskProgressService.subscribe(step);
			taskProgressService.startTracking(step, 2);
			taskProgressService.incrementProgress(step);
			emitter.complete();

			assertDoesNotThrow(() -> taskProgressService.stopTracking(step));
			verify(scheduledFuture).cancel(false);
		}

		@Test
		@DisplayName("throws when the step is already stopped")
		void stopTrackingThrowsWhenAlreadyStopped() {
			final WorkflowStep step = WorkflowStep.GENERATE;

			taskProgressService.subscribe(step);
			taskProgressService.startTracking(step, 2);
			taskProgressService.stopTracking(step);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> taskProgressService.stopTracking(step));
			assertEquals(TaskProgressService.STEP_STATE_NOT_FOUND_FOR_WORKFLOW_STEP.formatted(step), exception.getMessage());
		}

		@Test
		@DisplayName("does not propagate an unexpected failure raised while sending the final progress")
		void stopTrackingDoesNotThrowWhenSendFailsUnexpectedly() {
			final WorkflowStep step = WorkflowStep.PRE_CONFIGURE;

			try (final MockedConstruction<SseEmitter> ignored = mockConstruction(SseEmitter.class,
					(emitter, context) -> doThrow(new RuntimeException("unexpected send failure")).when(emitter).send(any(TaskProgressState.class)))) {
				taskProgressService.subscribe(step);
				taskProgressService.startTracking(step, 2);
				taskProgressService.incrementProgress(step);

				assertDoesNotThrow(() -> taskProgressService.stopTracking(step));
			}
		}
	}

	@Nested
	@DisplayName("incrementProgress")
	class IncrementProgressTest {

		@Test
		@DisplayName("throws when no progress tracking is active for the step")
		void incrementProgressThrowsWhenNotTracking() {
			final WorkflowStep step = WorkflowStep.DOWNLOAD;

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> taskProgressService.incrementProgress(step));
			assertEquals(TaskProgressService.STEP_STATE_NOT_FOUND_FOR_WORKFLOW_STEP.formatted(step), exception.getMessage());
		}
	}
}
