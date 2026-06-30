/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.workflow;

import static org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@RestController
@RequestMapping("/sdm-shared/workflow")
public class WorkflowController {
	private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowController.class);
	private final WorkflowService workflowService;
	private final TaskProgressService taskProgressService;

	public WorkflowController(
			final WorkflowService workflowService,
			final TaskProgressService taskProgressService) {
		this.workflowService = workflowService;
		this.taskProgressService = taskProgressService;
	}

	@GetMapping(path = "/subscribe", produces = TEXT_EVENT_STREAM_VALUE)
	public SseEmitter subscribe() {
		LOGGER.info("Subscribing to the workflow...");
		return workflowService.getEmitter();
	}

	@GetMapping(path = "/state")
	public ImmutableList<WorkflowState> getWorkflowStateList() {
		return workflowService.getWorkflowStateList();
	}

	@GetMapping(path = "/progress/{step}/subscribe", produces = TEXT_EVENT_STREAM_VALUE)
	public SseEmitter subscribeTaskProgress(@PathVariable final WorkflowStep step) {
		LOGGER.info("Subscribing to task progress... [step: {}]", step);
		return taskProgressService.subscribe(step);
	}
}
