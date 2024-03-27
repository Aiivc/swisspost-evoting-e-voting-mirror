/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generate;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.GENERATE;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.SynchronizeStatus;
import ch.post.it.evoting.securedatamanager.shared.process.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionHandler;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
@ConditionalOnProperty("role.isSetup")
public class GenerateService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GenerateService.class);
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final WorkflowExceptionHandler workflowExceptionHandler;
	private final VotingCardSetRepository votingCardSetRepository;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final VotingCardSetGenerateBallotService votingCardSetGenerateBallotService;
	private final ReturnCodesPayloadsGenerateService returnCodesPayloadsGenerateService;

	public GenerateService(
			final VotingCardSetRepository votingCardSetRepository,
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final WorkflowExceptionHandler workflowExceptionHandler,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final VotingCardSetGenerateBallotService votingCardSetGenerateBallotService,
			final ReturnCodesPayloadsGenerateService returnCodesPayloadsGenerateService) {
		this.votingCardSetRepository = votingCardSetRepository;
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.workflowExceptionHandler = workflowExceptionHandler;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.votingCardSetGenerateBallotService = votingCardSetGenerateBallotService;
		this.returnCodesPayloadsGenerateService = returnCodesPayloadsGenerateService;
	}

	/**
	 * Generates the voting card set data. The generation contains 3 steps: generate the ballot box data, generate the ballot file and finally the
	 * Return Codes payloads.
	 *
	 * @param electionEventId The id of the election event.
	 * @return a boolean.
	 */
	public void generate(final String electionEventId) {

		LOGGER.info("Generating the voting card set. [electionEventId: {}]", electionEventId);

		workflowService.notifyInProgress(GENERATE);

		validateUUID(electionEventId);

		// Retrieve all voting card sets not yet generated.
		final List<String> downloadVotingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId, Status.VCS_DOWNLOADED);

		// If there are no voting card sets to generated, do nothing.
		if (!downloadVotingCardSetIds.isEmpty()) {
			LOGGER.info("Found voting card sets to generate. [electionEventId: {}, amount: {}]", electionEventId, downloadVotingCardSetIds.size());
		} else {
			LOGGER.info("No voting card sets to generate. [electionEventId: {}}", electionEventId);
		}

		// Run the generation asynchronously.
		final List<CompletableFuture<Void>> generateFutures = downloadVotingCardSetIds.stream()
				// Prepare the generate tasks.
				.map(votingCardSetId -> (Runnable) () -> {

					// Generate the needed data: ballot
					if (!votingCardSetGenerateBallotService.generateBallotData(electionEventId, votingCardSetId)) {
						throw new IllegalStateException(
								String.format("Some of the generates failed. [electionEventId: %s, votingCardSetId: %s]", electionEventId,
										votingCardSetId));
					}

					// Update voting card set status to GENERATING
					configurationEntityStatusService.update(Status.GENERATING.name(), votingCardSetId, votingCardSetRepository);

					// Generate the Return Codes payloads
					returnCodesPayloadsGenerateService.generate(electionEventId, votingCardSetId);
				})
				// Run the generate tasks.
				.map(generateTask -> CompletableFuture.runAsync(generateTask, executorService))
				.toList();

		CompletableFuture.allOf(generateFutures.toArray(new CompletableFuture[] {}))
				.thenRun(() -> {
					final List<String> generatedVotingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId,
							Status.GENERATED);
					checkState(votingCardSetRepository.findAllVotingCardSetIds(electionEventId).size() == generatedVotingCardSetIds.size(),
							"The voting card sets are not all generated. [electionEventId: %s, votingCardSetIds: %s]", electionEventId,
							generatedVotingCardSetIds);

					generatedVotingCardSetIds.stream().parallel()
							.forEach(votingCardSetId -> {
								configurationEntityStatusService.updateWithSynchronizedStatus(Status.SIGNED.name(), votingCardSetId,
										votingCardSetRepository, SynchronizeStatus.PENDING);
								LOGGER.info("Changed the status of the voting card set. [votingCardSetId: {}]", votingCardSetId);
							});

					workflowService.notifyComplete(GENERATE);
					LOGGER.info("Voting cards has been successfully generated. [electionEventId: {}]", electionEventId);
				})
				.exceptionally(throwable -> {
					final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(GENERATE, throwable);
					workflowService.notifyError(GENERATE, exceptionCode);
					LOGGER.error("Some of the generation failed. [electionEventId: {}}]", electionEventId, throwable);
					return null;
				});
	}

}
