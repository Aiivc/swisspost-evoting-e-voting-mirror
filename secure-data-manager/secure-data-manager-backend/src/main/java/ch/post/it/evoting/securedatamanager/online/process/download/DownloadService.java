/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.download;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.DOWNLOAD;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionHandler;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
public class DownloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(DownloadService.class);

	private final WorkflowService workflowService;
	private final ExecutorService singleThreadExecutorService;
	private final WorkflowExceptionHandler workflowExceptionHandler;
	private final VotingCardSetRepository votingCardSetRepository;
	private final VotingCardSetDownloadService votingCardSetDownloadService;

	public DownloadService(
			final WorkflowService workflowService,
			final ExecutorService singleThreadExecutorService,
			final WorkflowExceptionHandler workflowExceptionHandler,
			final VotingCardSetRepository votingCardSetRepository,
			final VotingCardSetDownloadService votingCardSetDownloadService) {
		this.workflowService = workflowService;
		this.singleThreadExecutorService = singleThreadExecutorService;
		this.workflowExceptionHandler = workflowExceptionHandler;
		this.votingCardSetRepository = votingCardSetRepository;
		this.votingCardSetDownloadService = votingCardSetDownloadService;
	}

	public void download(final String electionEventId) {
		LOGGER.debug("Downloading... [electionEventId: {}]", electionEventId);

		workflowService.notifyInProgress(DOWNLOAD);

		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId, Status.COMPUTED);

		final List<CompletableFuture<Void>> downloadFutures = votingCardSetIds.stream()
				.map(votingCardSetId -> {
					final Runnable downloadTask = () -> votingCardSetDownloadService.download(votingCardSetId, electionEventId);

					return CompletableFuture.runAsync(downloadTask, singleThreadExecutorService)
							.whenComplete(((unused, throwable) -> {
								if (throwable != null) {
									LOGGER.info("The voting card set download has failed. [votingCardSetId: {}]", votingCardSetId, throwable);
								} else {
									LOGGER.info("The voting card set has been successfully downloaded. [votingCardSetId: {}]", votingCardSetId);
								}
							}));
				})
				.toList();

		CompletableFuture.allOf(downloadFutures.toArray(new CompletableFuture[] {}))
				.thenRun(() -> {
					workflowService.notifyComplete(DOWNLOAD);
					LOGGER.info("The workflow step [{}] has been successfully processed.", DOWNLOAD.name());
				})
				.exceptionally(throwable -> {
					final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(DOWNLOAD, throwable);
					workflowService.notifyError(DOWNLOAD, exceptionCode);
					LOGGER.error("The workflow step [{}] has failed.", DOWNLOAD.name());
					throw new IllegalStateException(String.format("The workflow step [%s] failed.", DOWNLOAD.name()), throwable);
				});
	}

}
