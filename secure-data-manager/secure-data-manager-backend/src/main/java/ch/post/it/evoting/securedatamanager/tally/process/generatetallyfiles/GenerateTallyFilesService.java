/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.generatetallyfiles;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.COMPLETE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.GENERATE_TALLY_FILES;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
@ConditionalOnProperty("role.isTally")
public class GenerateTallyFilesService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GenerateTallyFilesService.class);
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final TallyComponentFilesService tallyComponentFilesService;

	public GenerateTallyFilesService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final TallyComponentFilesService tallyComponentFilesService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.tallyComponentFilesService = tallyComponentFilesService;
	}

	public void generatePrintFile(final String electionEventId) {
		LOGGER.info("Generating the print file. [electionEventId: {}]", electionEventId);

		CompletableFuture.runAsync(() -> {
					workflowService.notify(GENERATE_TALLY_FILES, IN_PROGRESS);
					tallyComponentFilesService.generate(electionEventId);
				}, executorService)
				.thenRun(() -> {
					workflowService.notify(GENERATE_TALLY_FILES, COMPLETE);
					LOGGER.info("The workflow step [{}] has been successfully processed.", GENERATE_TALLY_FILES.name());
				})
				.exceptionally(throwable -> {
					workflowService.notify(GENERATE_TALLY_FILES, ERROR);
					LOGGER.error("The workflow step [{}] has failed.", GENERATE_TALLY_FILES.name());
					throw new IllegalStateException(
							String.format("The workflow step [%s] failed.", GENERATE_TALLY_FILES.name()), throwable);
				});
	}
}
