/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.download;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.DOWNLOAD;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class DownloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DownloadService.class);

	private final boolean sequential;
	private final WorkflowStepRunner workflowStepRunner;
	private final VerificationCardSetRepository verificationCardSetRepository;
	private final VerificationCardSetDownloadService verificationCardSetDownloadService;

	public DownloadService(
			@Value("${download-genenclongcodeshares.sequential}")
			final boolean sequential,
			final WorkflowStepRunner workflowStepRunner,
			final VerificationCardSetRepository verificationCardSetRepository,
			final VerificationCardSetDownloadService verificationCardSetDownloadService) {
		this.sequential = sequential;
		this.workflowStepRunner = workflowStepRunner;
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.verificationCardSetDownloadService = verificationCardSetDownloadService;
	}

	public void download(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Downloading verification card sets... [electionEventId: {}]", electionEventId);

		final ImmutableList<String> verificationCardSetIds = verificationCardSetRepository.findAllVerificationCardSetIdsByStatus(electionEventId,
				Status.COMPUTED);

		final ImmutableList<WorkflowTask> workflowTasks = verificationCardSetIds.stream()
				.map(verificationCardSetId ->
						new WorkflowTask(
								() -> verificationCardSetDownloadService.download(electionEventId, verificationCardSetId),
								() -> LOGGER.info("Download of verification card set successful. [electionEventId: {}, verificationCardSetId: {}]",
										electionEventId, verificationCardSetId),
								throwable -> LOGGER.error(
										"Download of verification card set failed. [electionEventId: {}, verificationCardSetId: {}]",
										electionEventId, verificationCardSetId, throwable)
						)
				)
				.collect(toImmutableList());

		if (sequential) {
			workflowStepRunner.runSequential(DOWNLOAD, workflowTasks);
		} else {
			workflowStepRunner.run(DOWNLOAD, workflowTasks);
		}
	}

}
