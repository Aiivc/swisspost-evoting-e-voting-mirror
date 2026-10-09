/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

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

	private final ScheduledExecutorService scheduler;

	public TaskProgressService(final ScheduledExecutorService taskProgressScheduler) {
		this.scheduler = taskProgressScheduler;
	}

	/**
	 * Creates a fresh SSE emitter that will receive periodic progress updates for the given workflow step.
	 *
	 * <p>Each call returns a brand-new emitter and re-sends the current progress on it, so that an operator who navigates
	 * away and back (closing and reopening the progress stream) sees the progress bar repaint instead of receiving a
	 * stale, already-completed emitter. Any previous emitter for the step is completed before the new one is returned.</p>
	 *
	 * @param step the workflow step. Must be non-null.
	 * @return a fresh {@link SseEmitter} for the progress stream.
	 */
	public SseEmitter subscribe(final WorkflowStep step) {
		return states.computeIfAbsent(step, StepState::new).newSubscription();
	}

	/**
	 * Starts tracking progress for the given workflow step.
	 *
	 * <p>If {@link #subscribe} has not yet been called for this step (e.g. for steps with no pre-workflow task where
	 * {@code startTracking} fires synchronously before the subscribe request arrives), the state is created here so
	 * that {@code subscribe} can retrieve the same state when it is called shortly after.</p>
	 *
	 * @param step       the workflow step. Must be non-null.
	 * @param totalItems the total number of items to process. Must be positive.
	 */
	public void startTracking(final WorkflowStep step, final int totalItems) {
		states.computeIfAbsent(step, StepState::new).start(totalItems, scheduler);
	}

	/**
	 * Increments the progress for the given workflow step by one completed item. This is a convenience method for tasks that report fine-grained
	 * progress via {@link WorkflowTask#subtaskCount()}.
	 *
	 * @throws IllegalStateException if no progress tracking is active for the step.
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
		final StepState stepState = states.remove(step);
		checkState(stepState != null, STEP_STATE_NOT_FOUND_FOR_WORKFLOW_STEP, step);
		stepState.stop();
	}

	private static class StepState {

		private final WorkflowStep step;
		private final AtomicReference<Subscription> currentSubscription = new AtomicReference<>();

		private TaskProgressTracker tracker;
		private ScheduledFuture<?> scheduledPush;

		private StepState(final WorkflowStep step) {
			this.step = step;
		}

		private SseEmitter initEmitter() {
			final SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
			emitter.onTimeout(emitter::complete);
			emitter.onError(emitter::completeWithError);

			return emitter;
		}

		public SseEmitter newSubscription() {
			final Subscription next = new Subscription(initEmitter());

			// Install the new subscription before completing the previous one, so that a concurrent push targets the new emitter.
			final Subscription previous = currentSubscription.getAndSet(next);
			if (previous != null) {
				try {
					previous.emitter.complete();
				} catch (final RuntimeException e) {
					LOGGER.debug("Failed to complete the previous SSE emitter on resubscribe. [step: {}]", step, e);
				}
			}

			return next.emitter;
		}

		public void start(final int totalItems, final ScheduledExecutorService scheduler) {
			tracker = new TaskProgressTracker(totalItems);
			scheduledPush = scheduler.scheduleAtFixedRate(this::pushProgress, 0, PROGRESS_PUSH_INTERVAL_MS, TimeUnit.MILLISECONDS);
		}

		public void incrementProgress() {
			tracker.incrementCompleted();
		}

		public void stop() {
			try {
				if (scheduledPush != null) {
					scheduledPush.cancel(false);
				}
				pushProgress();
			} finally {
				final Subscription current = currentSubscription.get();
				if (current != null) {
					try {
						current.emitter.complete();
					} catch (final RuntimeException e) {
						LOGGER.debug("Failed to complete the SSE emitter on stop. [step: {}]", step, e);
					}
				}
			}
		}

		private void pushProgress() {
			final TaskProgressTracker currentTracker = tracker;
			final Subscription current = currentSubscription.get();
			if (currentTracker == null || current == null) {
				return;
			}

			final TaskProgressState progress = currentTracker.getProgress();

			// Only send if progress has changed since the last push on this subscription.
			if (current.lastSent.getAndSet(progress.completedItems()) == progress.completedItems()) {
				return;
			}

			try {
				current.emitter.send(progress);
			} catch (final IOException | IllegalStateException e) {
				// Expected when the operator has navigated away and the SSE stream is already closed.
				LOGGER.debug("Failed to send task progress via SSE; the stream is likely closed. [step: {}]", step, e);
			} catch (final RuntimeException e) {
				LOGGER.warn("Unexpected failure while sending task progress via SSE. [step: {}]", step, e);
			}
		}

		private static final class Subscription {

			private final SseEmitter emitter;
			private final AtomicInteger lastSent = new AtomicInteger(-1);

			private Subscription(final SseEmitter emitter) {
				this.emitter = emitter;
			}
		}
	}
}
