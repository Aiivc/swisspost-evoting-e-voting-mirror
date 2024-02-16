/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.COMPLETE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.GENERATE_PRINT_FILE;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
@ConditionalOnProperty("role.isSetup")
public class GeneratePrintFileService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GeneratePrintFileService.class);
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final SetupComponentEvotingPrintService setupComponentEvotingPrintService;

	public GeneratePrintFileService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final SetupComponentEvotingPrintService setupComponentEvotingPrintService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.setupComponentEvotingPrintService = setupComponentEvotingPrintService;
	}

	public void generatePrintFile(final String electionEventId) {
		LOGGER.info("Generating the print file. [electionEventId: {}]", electionEventId);

		CompletableFuture.runAsync(() -> {
					workflowService.notify(GENERATE_PRINT_FILE, IN_PROGRESS);
					setupComponentEvotingPrintService.generatePrintFile(electionEventId);
				}, executorService)
				.thenRun(() -> {
					workflowService.notify(GENERATE_PRINT_FILE, COMPLETE);
					LOGGER.info("The workflow step [{}] has been successfully processed.", GENERATE_PRINT_FILE.name());
				})
				.exceptionally(throwable -> {
					workflowService.notify(GENERATE_PRINT_FILE, ERROR);
					LOGGER.error("The workflow step [{}] has failed.", GENERATE_PRINT_FILE.name());
					throw new IllegalStateException(
							String.format("The workflow step [%s] failed.", GENERATE_PRINT_FILE.name()), throwable);
				});
	}
}
