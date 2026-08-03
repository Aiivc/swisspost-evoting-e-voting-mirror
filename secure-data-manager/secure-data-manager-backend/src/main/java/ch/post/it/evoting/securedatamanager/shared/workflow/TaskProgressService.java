/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Manages task progress tracking and SSE-based progress streaming for workflow steps. Any workflow step can opt-in to progress tracking by calling
 * {@link #startTracking(WorkflowStep, int)} and later {@link #stopTracking(WorkflowStep)}.
 */
@Service
public class TaskProgressService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TaskProgressService.class);
	private static final long PROGRESS_PUSH_INTERVAL_MS = 500;
	public static final String STEP_STATE_NOT_FOUND_FOR_WORKFLOW_STEP = "Step state not found for workflow step %s";

	private final ConcurrentHashMap<WorkflowStep, StepState> states = new ConcurrentHashMap<>();

	private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
		final Thread thread = new Thread(r, "task-progress-sse");
		thread.setDaemon(true);
		return thread;
	});

	/**
	 * Creates or retrieves an SSE emitter that will receive periodic progress updates for the given workflow step.
	 *
	 * <p>If {@link #startTracking} was already called for this step (e.g. for steps with no pre-workflow task where
	 * {@code startTracking} fires synchronously before the subscribe request arrives), the existing state and its
	 * emitter are reused so that progress updates are not lost.</p>
	 *
	 * @param step the workflow step. Must be non-null.
	 * @return a {@link SseEmitter} for the progress stream.
	 */
	public SseEmitter subscribe(final WorkflowStep step) {
		return states.computeIfAbsent(step, StepState::new).getSseEmitter();
	}

	/**
	 * Starts tracking progress for the given workflow step.
	 *
	 * <p>If {@link #subscribe} has not yet been called for this step (e.g. for steps with no pre-workflow task where
	 * {@code startTracking} fires synchronously before the subscribe request arrives), the state is created here so
	 * that {@code subscribe} can retrieve the same state and emitter when it is called shortly after.</p>
	 *
	 * @param step       the workflow step. Must be non-null.
	 * @param totalItems the total number of items to process. Must be positive.
	 */
	public void startTracking(final WorkflowStep step, final int totalItems) {
		states.computeIfAbsent(step, StepState::new).start(totalItems, scheduler);
	}

	/**
	 * Increments the progress for the given workflow step by one completed item. This is a convenience method for tasks that report fine-grained
	 * progress via {@link WorkflowTask#subtaskCount()}. Does nothing if no tracking is active for the step.
	 */
	public void incrementProgress(final WorkflowStep step) {
		final StepState stepState = states.get(step);
		checkState(stepState != null, STEP_STATE_NOT_FOUND_FOR_WORKFLOW_STEP, step);
		stepState.incrementProgress();
	}

	/**
	 * Stops tracking progress for the given workflow step. Sends a final progress snapshot and completes the SSE emitter.
	 */
	public void stopTracking(final WorkflowStep step) {
		final StepState stepState = states.get(step);
		checkState(stepState != null, STEP_STATE_NOT_FOUND_FOR_WORKFLOW_STEP, step);
		stepState.stop();
		states.remove(step);
	}

	@PreDestroy
	void shutdown() {
		scheduler.shutdownNow();
	}

	private static class StepState {

		private final WorkflowStep step;
		private final SseEmitter sseEmitter;
		private final AtomicInteger lastSentCompletedItems;

		private TaskProgressTracker tracker;
		private ScheduledFuture<?> scheduledPush;

		private StepState(final WorkflowStep step) {
			this.step = step;
			this.sseEmitter = initEmitter();
			lastSentCompletedItems = new AtomicInteger(-1);
		}

		private SseEmitter initEmitter() {
			final SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
			emitter.onTimeout(emitter::complete);
			emitter.onError(emitter::completeWithError);

			return emitter;
		}

		public void start(final int totalItems, final ScheduledExecutorService scheduler) {
			tracker = new TaskProgressTracker(totalItems);
			lastSentCompletedItems.set(-1);
			scheduledPush = scheduler.scheduleAtFixedRate(this::pushProgress, 0, PROGRESS_PUSH_INTERVAL_MS, TimeUnit.MILLISECONDS);
		}

		public void incrementProgress() {
			tracker.incrementCompleted();
		}

		public void stop() {
			pushProgress();
			sseEmitter.complete();
			scheduledPush.cancel(false);
		}

		public SseEmitter getSseEmitter() {
			return sseEmitter;
		}

		private void pushProgress() {
			final TaskProgressState progress = tracker.getProgress();

			// Only send if progress has changed since the last push.
			if (lastSentCompletedItems.getAndSet(progress.completedItems()) == progress.completedItems()) {
				return;
			}

			try {
				sseEmitter.send(progress);
			} catch (final IOException e) {
				LOGGER.debug("Failed to send task progress via SSE, client likely disconnected. [step: {}]", step, e);
			}
		}
	}
}
