/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.UPLOAD_CONFIGURATION_1;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class UploadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(UploadService.class);

	private final BallotBoxService ballotBoxService;
	private final BallotUploadService ballotUploadService;
	private final VotingCardSetUploadService votingCardSetUploadService;
	private final ElectoralBoardsUploadService electoralBoardsUploadService;
	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;

	public UploadService(
			final BallotBoxService ballotBoxService,
			final BallotUploadService ballotUploadService,
			final VotingCardSetUploadService votingCardSetUploadService,
			final ElectoralBoardsUploadService electoralBoardsUploadService,
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner) {
		this.ballotBoxService = ballotBoxService;
		this.ballotUploadService = ballotUploadService;
		this.votingCardSetUploadService = votingCardSetUploadService;
		this.electoralBoardsUploadService = electoralBoardsUploadService;
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
	}

	public void upload(final String electionEventId, final WorkflowStep uploadConfigurationStep) {
		LOGGER.debug("Uploading the election configuration. [electionEventId: {}]", electionEventId);

		workflowCompletableFutureRunner.run(uploadConfigurationStep, () -> {
			if (uploadConfigurationStep.equals(UPLOAD_CONFIGURATION_1)) {
				ballotUploadService.uploadBallots(electionEventId);
				votingCardSetUploadService.uploadVotingCardSets(electionEventId);
			} else {
				ballotBoxService.updateStatuses(electionEventId);
				electoralBoardsUploadService.uploadSignedAuthenticationContextConfiguration(electionEventId);
			}
		});
	}
}
