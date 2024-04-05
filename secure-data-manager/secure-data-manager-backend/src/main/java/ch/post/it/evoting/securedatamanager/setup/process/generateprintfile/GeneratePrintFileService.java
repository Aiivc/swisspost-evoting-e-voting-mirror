/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.GENERATE_PRINT_FILE;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;

@Service
@ConditionalOnProperty("role.isSetup")
public class GeneratePrintFileService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GeneratePrintFileService.class);

	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;
	private final SetupComponentEvotingPrintService setupComponentEvotingPrintService;

	public GeneratePrintFileService(
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner,
			final SetupComponentEvotingPrintService setupComponentEvotingPrintService) {
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
		this.setupComponentEvotingPrintService = setupComponentEvotingPrintService;
	}

	public void generatePrintFile(final String electionEventId) {
		LOGGER.info("Generating the print file. [electionEventId: {}]", electionEventId);

		workflowCompletableFutureRunner.run(GENERATE_PRINT_FILE, () -> setupComponentEvotingPrintService.generatePrintFile(electionEventId));
	}

	public PrintInfo getPrintInfo() {
		final String filename = setupComponentEvotingPrintService.getPrintFileName();
		final String filepath = setupComponentEvotingPrintService.getPrintOutputDirectory();
		return new PrintInfo(filepath, filename);
	}
}
