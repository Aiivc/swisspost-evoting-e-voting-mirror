/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.precompute;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_COMPUTE;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.BallotRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionHandler;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
@ConditionalOnProperty("role.isSetup")
public class PreComputeService {
	private static final Logger LOGGER = LoggerFactory.getLogger(PreComputeService.class);

	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final BallotRepository ballotRepository;
	private final BallotConfigService ballotConfigService;
	private final VotingCardSetRepository votingCardSetRepository;
	private final WorkflowExceptionHandler workflowExceptionHandler;
	private final FixedBaseOptimizationsService fixedBaseOptimizationsService;
	private final VerificationCardSetPreComputeService verificationCardSetPreComputeService;

	public PreComputeService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final BallotRepository ballotRepository,
			final BallotConfigService ballotConfigService,
			final VotingCardSetRepository votingCardSetRepository,
			final WorkflowExceptionHandler workflowExceptionHandler,
			final FixedBaseOptimizationsService fixedBaseOptimizationsService,
			final VerificationCardSetPreComputeService verificationCardSetPreComputeService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.ballotRepository = ballotRepository;
		this.ballotConfigService = ballotConfigService;
		this.votingCardSetRepository = votingCardSetRepository;
		this.workflowExceptionHandler = workflowExceptionHandler;
		this.fixedBaseOptimizationsService = fixedBaseOptimizationsService;
		this.verificationCardSetPreComputeService = verificationCardSetPreComputeService;
	}

	/**
	 * Implements the pre-compute process:
	 * <ul>
	 *     <li>update the ballots,</li>
	 *     <li>limit the number of values in the cache,</li>
	 *     <li>pre-compute the voting card sets.</li>
	 * </ul>
	 *
	 * @param electionEventId the election event id. Must be non-null and valid.
	 */
	public void preCompute(final String electionEventId) {
		validateUUID(electionEventId);
		LOGGER.debug("Pre-computing the election event... [electionEventId:{}]", electionEventId);

		workflowService.notifyInProgress(PRE_COMPUTE);

		// Ballots update
		final List<String> ballotIds = ballotRepository.listIds(electionEventId);
		ballotIds.forEach(ballotId -> {
			try {
				ballotConfigService.updateBallot(electionEventId, ballotId);
			} catch (final ResourceNotFoundException e) {
				final String errorMessage = String.format("Failed to update ballot. [electionEventId: %s, ballotId: %s]", electionEventId, ballotId);
				throw new IllegalStateException(errorMessage, e);
			}
		});

		// Limit the number of small primes and public keys saved in the cache
		fixedBaseOptimizationsService.prepareFixedBaseOptimizations(electionEventId);

		// Voting card sets pre-computation
		// Retrieve all voting card sets not yet pre-computed.
		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId, Status.LOCKED);

		// Run the pre-computations asynchronously.
		final List<CompletableFuture<Void>> precomputeFutures = votingCardSetIds.stream()
				// Prepare the pre-computation tasks.
				.map(votingCardSetId -> (Runnable) () -> {
					try {
						// Construct the matching verification card set context.
						final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);
						final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);

						final VerificationCardSet precomputeContext = new VerificationCardSet(electionEventId, ballotBoxId, votingCardSetId,
								verificationCardSetId);

						verificationCardSetPreComputeService.preComputeVerificationCardSet(precomputeContext);
					} catch (final ResourceNotFoundException e) {
						throw new IllegalStateException(
								String.format("Failed to pre-compute voting card set. [electionEventId: %s, votingCardSetId: %s]",
										electionEventId, votingCardSetId), e);
					}
				})
				// Run the pre-computation tasks.
				.map(preComputeTask -> CompletableFuture.runAsync(preComputeTask, executorService))
				.toList();

		CompletableFuture.allOf(precomputeFutures.toArray(new CompletableFuture[] {}))
				.thenRun(() -> {
					workflowService.notifyComplete(PRE_COMPUTE);
					LOGGER.info("The election event has been successfully pre-computed. [electionEventId: {}]", electionEventId);
				})
				.exceptionally(throwable -> {
					final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(PRE_COMPUTE, throwable);
					workflowService.notifyError(PRE_COMPUTE, exceptionCode);
					LOGGER.error("Some of the pre-computations failed. [electionEventId: {}}]", electionEventId, throwable);
					return null;
				});

	}
}
