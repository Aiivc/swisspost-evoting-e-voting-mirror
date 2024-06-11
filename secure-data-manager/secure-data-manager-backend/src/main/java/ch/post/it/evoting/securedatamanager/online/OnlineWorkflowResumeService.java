/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.online.process.compute.ComputeService;
import ch.post.it.evoting.securedatamanager.online.process.download.DownloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class OnlineWorkflowResumeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(OnlineWorkflowResumeService.class);

	private final ComputeService computeService;
	private final DownloadService downloadService;
	private final WorkflowService workflowService;
	private final ElectionEventService electionEventService;

	public OnlineWorkflowResumeService(
			final ComputeService computeService,
			final DownloadService downloadService,
			final WorkflowService workflowService,
			final ElectionEventService electionEventService) {
		this.computeService = computeService;
		this.downloadService = downloadService;
		this.workflowService = workflowService;
		this.electionEventService = electionEventService;
	}

	public void resumeWorkflow() {
		// If the compute step is in progress, resume the computation.
		if (workflowService.isStepInProgress(WorkflowStep.COMPUTE)) {
			LOGGER.info("Resume the computation step.");
			computeService.compute(electionEventService.findElectionEventId());
			return;
		}

		// If the download step is in progress, resume the download.
		if (workflowService.isStepInProgress(WorkflowStep.DOWNLOAD)) {
			LOGGER.info("Resume the computation step.");
			downloadService.download(electionEventService.findElectionEventId());
			return;
		}
	}
}
