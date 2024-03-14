/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.generatetallyfiles;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.GENERATE_TALLY_FILES;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;

@Service
@ConditionalOnProperty("role.isTally")
public class GenerateTallyFilesService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GenerateTallyFilesService.class);

	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;
	private final TallyComponentFilesService tallyComponentFilesService;

	public GenerateTallyFilesService(
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner,
			final TallyComponentFilesService tallyComponentFilesService) {
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
		this.tallyComponentFilesService = tallyComponentFilesService;
	}

	public void generateTallyFiles(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.info("Generating the tally files... [electionEventId: {}]", electionEventId);

		workflowCompletableFutureRunner.run(GENERATE_TALLY_FILES, () -> tallyComponentFilesService.generate(electionEventId));
	}
}
