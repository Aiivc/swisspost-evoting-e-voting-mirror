/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.COMPLETE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.ERROR;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.UPLOAD_CONFIGURATION_1;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class UploadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(UploadService.class);

	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final BallotBoxService ballotBoxService;
	private final BallotUploadService ballotUploadService;
	private final VotingCardSetUploadService votingCardSetUploadService;
	private final ElectoralBoardsUploadService electoralBoardsUploadService;

	public UploadService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final BallotBoxService ballotBoxService,
			final BallotUploadService ballotUploadService,
			final VotingCardSetUploadService votingCardSetUploadService,
			final ElectoralBoardsUploadService electoralBoardsUploadService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.ballotBoxService = ballotBoxService;
		this.ballotUploadService = ballotUploadService;
		this.votingCardSetUploadService = votingCardSetUploadService;
		this.electoralBoardsUploadService = electoralBoardsUploadService;
	}

	public void upload(final String electionEventId, final WorkflowStep uploadConfigurationStep) {
		LOGGER.debug("Uploading the election configuration. [electionEventId: {}]", electionEventId);

		workflowService.notify(uploadConfigurationStep, IN_PROGRESS);

		CompletableFuture.runAsync(() -> {
					if (uploadConfigurationStep.equals(UPLOAD_CONFIGURATION_1)) {
						ballotUploadService.uploadBallots(electionEventId);
						votingCardSetUploadService.uploadVotingCardSets(electionEventId);
					} else {
						ballotBoxService.updateStatuses(electionEventId);
						electoralBoardsUploadService.uploadSignedAuthenticationContextConfiguration(electionEventId);
					}
				}, executorService)
				.thenRun(() -> {
					workflowService.notify(uploadConfigurationStep, COMPLETE);
					LOGGER.info("The workflow step [{}] has been successfully processed.", uploadConfigurationStep.name());
				})
				.exceptionally(throwable -> {
					workflowService.notify(uploadConfigurationStep, ERROR);
					LOGGER.error("The workflow step [{}] has failed.", uploadConfigurationStep.name());
					throw new IllegalStateException(
							String.format("The workflow step [%s] failed.", uploadConfigurationStep.name()), throwable);
				});
	}
}
