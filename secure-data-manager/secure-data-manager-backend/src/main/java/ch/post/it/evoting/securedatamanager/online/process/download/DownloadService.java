/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.download;

import static ch.post.it.evoting.securedatamanager.shared.process.Status.COMPUTED;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.DOWNLOAD;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus;

@Service
public class DownloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(DownloadService.class);

	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final VotingCardSetRepository votingCardSetRepository;
	private final VotingCardSetDownloadService votingCardSetDownloadService;

	public DownloadService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final VotingCardSetRepository votingCardSetRepository,
			final VotingCardSetDownloadService votingCardSetDownloadService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.votingCardSetRepository = votingCardSetRepository;
		this.votingCardSetDownloadService = votingCardSetDownloadService;
	}

	public void download(final String electionEventId) {
		LOGGER.debug("Downloading... [electionEventId: {}]", electionEventId);

		workflowService.notify(DOWNLOAD, IN_PROGRESS);

		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId, COMPUTED);

		final List<CompletableFuture<Void>> downloadFutures = votingCardSetIds.stream()
				.map(votingCardSetId -> (Runnable) () -> votingCardSetDownloadService.download(votingCardSetId, electionEventId))
				.map(downloadTask -> CompletableFuture.runAsync(downloadTask, executorService))
				.toList();

		CompletableFuture.allOf(downloadFutures.toArray(new CompletableFuture[] {}))
				.thenRun(() -> {
					workflowService.notify(DOWNLOAD, WorkflowStatus.COMPLETE);
					LOGGER.info("The workflow step [{}] has been successfully processed.", DOWNLOAD.name());
				})
				.exceptionally(throwable -> {
					workflowService.notify(DOWNLOAD, WorkflowStatus.ERROR);
					LOGGER.error("The workflow step [{}] has failed.", DOWNLOAD.name());
					throw new IllegalStateException(
							String.format("The workflow step [%s] failed.", DOWNLOAD.name()), throwable);
				});

	}

}
