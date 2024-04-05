/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.NONE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.valueOf;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.COMPLETE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IDLE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.READY;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.DECRYPT_BALLOT_BOX;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.DOWNLOAD_BALLOT_BOX;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.MIX_BALLOT_BOX;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ch.post.it.evoting.evotinglibraries.domain.election.BallotBox;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@Service
public class WorkflowService {

	private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowService.class);
	private SseEmitter emitter;

	private final boolean isVoterPortalEnabled;
	private final boolean isTally;
	private final boolean isSetup;
	private final BallotBoxService ballotBoxService;
	private final WorkflowLogService workflowLogService;
	private final ElectionEventService electionEventService;

	public WorkflowService(
			final BallotBoxService ballotBoxService,
			final WorkflowLogService workflowLogService,
			final ElectionEventService electionEventService,
			@Value("${voter.portal.enabled}")
			final boolean isVoterPortalEnabled,
			@Value("${role.isTally}")
			final boolean isTally,
			@Value("${role.isSetup}")
			final boolean isSetup) {
		this.ballotBoxService = ballotBoxService;
		this.workflowLogService = workflowLogService;
		this.electionEventService = electionEventService;
		this.isVoterPortalEnabled = isVoterPortalEnabled;
		this.isTally = isTally;
		this.isSetup = isSetup;
	}

	public SseEmitter getEmitter() {
		if (emitter != null) {
			LOGGER.info("Return already existing emitter.");
			return emitter;
		}
		emitter = new SseEmitter(Long.MAX_VALUE);
		emitter.onCompletion(() -> LOGGER.info("Emitter complete"));
		emitter.onTimeout(() -> {
					LOGGER.info("Emitter timeout");
					emitter.complete();
				}
		);
		LOGGER.info("Created a new emitter.");
		return emitter;
	}

	/**
	 * Provides a state list for all the workflow steps of the current server mode.
	 *
	 * @return workflow state list.
	 */
	public List<WorkflowState> getWorkflowStateList() {
		final ServerMode serverMode = this.getServerMode();
		final List<WorkflowLog> workflowLogs = workflowLogService.findLogs();

		// To get first step at READY state, initial value is true.
		final AtomicBoolean readiness = new AtomicBoolean(true);

		// Loop on the current server mode steps.
		return Arrays.stream(WorkflowStep.values())
				.filter(workflowStep -> serverMode.equals(workflowStep.getMode()))
				.flatMap(workflowStep -> {
					// Special cases for children states linked to ballotBoxIds
					if (MIX_BALLOT_BOX.equals(workflowStep)
							|| DOWNLOAD_BALLOT_BOX.equals(workflowStep)
							|| DECRYPT_BALLOT_BOX.equals(workflowStep)) {
						final String electionEventId = electionEventService.findElectionEventId();
						if (electionEventId != null) {
							return ballotBoxService.getBallotBoxes(electionEventId).stream()
									.map(ballotBox -> {
										readiness.set(getChildStepReadiness(workflowStep, ballotBox.id()));
										return buildState(workflowStep, ballotBox.id(), workflowLogs, readiness);
									});
						} else {
							return Stream.of(buildState(workflowStep, "", workflowLogs, readiness));
						}
					} else {
						return Stream.of(buildState(workflowStep, "", workflowLogs, readiness));
					}
				}).toList();
	}

	public WorkflowStep getCurrentWorkflowStep() {
		return getWorkflowStateList().stream()
				.filter(workflowState -> workflowState.status().equals(READY) || workflowState.status().equals(IN_PROGRESS))
				.map(WorkflowState::step)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("Cannot determine the current workflow step."));
	}

	private WorkflowState buildState(final WorkflowStep workflowStep, final String contextId, final List<WorkflowLog> workflowLogs,
			final AtomicBoolean readiness) {

		// Look up for start log
		final WorkflowLog startLog = workflowLogs.stream()
				.filter(workflowLog -> workflowLog.workflowStep().equals(workflowStep.name()))
				.filter(workflowLog -> workflowLog.contextId().equals(contextId))
				.filter(workflowLog -> IN_PROGRESS.name().equals(workflowLog.status()))
				.max(Comparator.comparing(WorkflowLog::logDate))
				.orElse(null);

		if (startLog == null) {
			// No start log for current step, decides if state is READY or IDLE based on readiness.
			if (readiness.get()) {
				readiness.set(false);
				return new WorkflowState(workflowStep, null, null, READY, contextId, NONE);
			} else {
				return new WorkflowState(workflowStep, null, null, IDLE, contextId, NONE);
			}
		}

		// Start log exists, look up for end log
		final WorkflowLog endLog = workflowLogs.stream()
				.filter(workflowLog -> workflowLog.workflowStep().equals(workflowStep.name()))
				.filter(workflowLog -> workflowLog.contextId().equals(contextId))
				.filter(workflowLog -> COMPLETE.name().equals(workflowLog.status())
						|| ERROR.name().equals(workflowLog.status())
						|| (READY.name().equals(workflowLog.status()) && workflowStep.isFractionable()))
				.max(Comparator.comparing(WorkflowLog::logDate))
				.orElse(null);

		if (endLog != null && endLog.logDate().isAfter(startLog.logDate())) {
			// End log exists and is after start log, returns COMPLETE, ERROR or READY state.
			// READY state is when forcing parent to go IN_PROGRESS->READY when not all children are COMPLETE.

			// ERROR.
			if (ERROR.name().equals(endLog.status())) {
				return new WorkflowState(workflowStep, startLog.logDate(), endLog.logDate(), ERROR, startLog.contextId(),
						valueOf(endLog.exceptionCode()));
			}
			// Next step will be READY.
			if (COMPLETE.name().equals(endLog.status())) {
				readiness.set(true);
			}
			// COMPLETE or READY.
			return new WorkflowState(workflowStep, startLog.logDate(), endLog.logDate(), WorkflowStatus.valueOf(endLog.status()),
					startLog.contextId(), NONE);
		} else {
			// End log not exists, returns IN_PROGRESS state
			return new WorkflowState(workflowStep, startLog.logDate(), null, IN_PROGRESS, startLog.contextId(), NONE);
		}
	}

	private void notify(final WorkflowStep step, final WorkflowStatus status, final String contextId, final WorkflowExceptionCode exceptionCode) {
		workflowLogService.saveLog(step, status, contextId, exceptionCode);

		if (ERROR.equals(status)) {
			LOGGER.error("Workflow failed. [step: {}, status: {}, contextId: {}, exceptionCode: {}] has failed.", step, status, contextId,
					exceptionCode.name());
		} else {
			LOGGER.info("Workflow notification. [step: {}, status: {}, contextId: {}].", step, status, contextId);
		}

		// Notify subscribers.
		final WorkflowState workflowState = this.getState(step, contextId);
		checkState(Objects.nonNull(workflowState), "Invalid workflow state. [step: %s, status: %s, contextId: %s]", step, status, contextId);
		this.sendMessage(workflowState);

		// Verify children states to determine parent state.
		if (COMPLETE.equals(status) && (DOWNLOAD_BALLOT_BOX.equals(step) || DECRYPT_BALLOT_BOX.equals(step))) {
			final String electionEventId = electionEventService.findElectionEventId();
			final List<BallotBox> ballotBoxes = ballotBoxService.getBallotBoxes(electionEventId);
			final List<WorkflowState> ballotBoxStateList = ballotBoxes.stream().map(ballotBox -> getState(step, ballotBox.id())).toList();

			// Check if all children to completed to set parent to COMPLETE.
			final boolean allComplete = ballotBoxStateList.stream()
					.allMatch(ballotBoxState -> {
						if (ballotBoxState != null) {
							return COMPLETE.equals(ballotBoxState.status());
						}
						return false;
					});
			if (allComplete) {
				// Notify parent step as COMPLETE.
				notify(step.getParent(), COMPLETE, "", NONE);
				return;
			}

			// Check if one child is still in progress.
			final boolean inProgress = ballotBoxStateList.stream()
					.anyMatch(ballotBoxState -> {
						if (ballotBoxState != null) {
							return IN_PROGRESS.equals(ballotBoxState.status());
						}
						return false;
					});

			// If no child is in progress, parent is not in progress anymore and must be forced to return to READY state by sending a notification.
			if (!inProgress) {
				notify(step.getParent(), READY, "", NONE);
			}
		}
	}

	public void notifyInProgress(final WorkflowStep step, final String contextId) {
		notify(step, IN_PROGRESS, contextId, NONE);
	}

	public void notifyInProgress(final WorkflowStep step) {
		notifyInProgress(step, "");

	}

	public void notifyComplete(final WorkflowStep step, final String contextId) {
		notify(step, COMPLETE, contextId, NONE);
	}

	public void notifyComplete(final WorkflowStep step) {
		notifyComplete(step, "");
	}

	public void notifyError(final WorkflowStep step, final String contextId, final WorkflowExceptionCode exceptionCode) {
		notify(step, ERROR, contextId, exceptionCode);
	}

	public void notifyError(final WorkflowStep step, final WorkflowExceptionCode exceptionCode) {
		notifyError(step, "", exceptionCode);
	}

	public ServerMode getServerMode() {
		if (!isTally && !isSetup && isVoterPortalEnabled) {
			return ServerMode.SERVER_MODE_ONLINE;
		}
		if (isSetup && !isVoterPortalEnabled) {
			return ServerMode.SERVER_MODE_SETUP;
		}
		if (isTally && !isVoterPortalEnabled) {
			return ServerMode.SERVER_MODE_TALLY;
		}

		throw new IllegalStateException(String.format(
				"Application has an unexpected configuration for the workflow management. [isVoterPortalEnabled: %s, isTally: %s, isSetup: %s]",
				isVoterPortalEnabled, isTally, isSetup));
	}

	public boolean isStepComplete(final WorkflowStep step) {
		return stepHasStatus(step, WorkflowStatus.COMPLETE);
	}

	public boolean isStepReady(final WorkflowStep step) {
		return stepHasStatus(step, WorkflowStatus.READY);
	}

	public boolean isStepInProgress(final WorkflowStep step) {
		return stepHasStatus(step, IN_PROGRESS);
	}

	private boolean stepHasStatus(final WorkflowStep step, final WorkflowStatus workflowStatus) {
		final WorkflowState workflowState = getState(step, "");
		if (workflowState != null) {
			return workflowStatus.equals(workflowState.status());
		}
		return false;
	}

	private WorkflowState getState(final WorkflowStep step, final String contextId) {
		checkNotNull(step);

		return this.getWorkflowStateList().stream()
				.filter(workflowState -> workflowState.step().equals(step))
				.filter(workflowState -> workflowState.contextId().equals(contextId))
				.findFirst()
				.orElse(null);
	}

	private void sendMessage(final WorkflowState state) {
		if (emitter == null) {
			LOGGER.warn("No emitter available");
			return;
		}
		try {
			emitter.send(state);
			LOGGER.info("Message sent. [step: {}, status: {}, contextId: {}]", state.step(), state.status(), state.contextId());
		} catch (final IOException e) {
			emitter.complete();
		}
	}

	private boolean getChildStepReadiness(final WorkflowStep workflowStep, final String contextId) {
		return switch (workflowStep) {
			case MIX_BALLOT_BOX -> isBallotBoxMixable(contextId);
			case DOWNLOAD_BALLOT_BOX -> hasCompleteLog(MIX_BALLOT_BOX, contextId);
			case DECRYPT_BALLOT_BOX -> hasCompleteLog(DOWNLOAD_BALLOT_BOX, contextId);
			default -> false;
		};
	}

	private boolean isBallotBoxMixable(final String ballotBoxId) {
		final boolean isTestBallotBox = ballotBoxService.isTestBallotBox(ballotBoxId);
		final LocalDateTime ballotBoxFinishDate = ballotBoxService.getDateTo(ballotBoxId);
		final int gracePeriod = ballotBoxService.getGracePeriod(ballotBoxId);
		final boolean afterGracePeriod = LocalDateTime.now().isAfter(ballotBoxFinishDate.plusSeconds(gracePeriod));

		return isTestBallotBox || afterGracePeriod;
	}

	private boolean hasCompleteLog(final WorkflowStep workflowStep, final String contextId) {
		final WorkflowLog complete = workflowLogService.findLogs(workflowStep).stream()
				.filter(workflowLog -> COMPLETE.name().equals(workflowLog.status()))
				.filter(workflowLog -> workflowLog.contextId().equals(contextId))
				.findFirst()
				.orElse(null);
		return complete != null;
	}

}
