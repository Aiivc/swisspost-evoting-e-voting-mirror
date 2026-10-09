/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.precompute;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_COMPUTE;

import java.time.Duration;
import java.time.Instant;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.toolbox.BigIntegerExponentiationOptimizer;
import ch.post.it.evoting.securedatamanager.setup.process.SetupKeyPairService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetEntity;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;
import ch.post.it.evoting.securedatamanager.shared.workflow.PreWorkflowTask;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@Service
@ConditionalOnProperty("role.isSetup")
public class PreComputeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PreComputeService.class);

	private final WorkflowStepRunner workflowStepRunner;
	private final SetupKeyPairService setupKeyPairService;
	private final BigIntegersOptimizations.BlockWidth blockWidth;
	private final VerificationCardSetService verificationCardSetService;
	private final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final VerificationCardSetPreComputeService verificationCardSetPreComputeService;

	public PreComputeService(
			final WorkflowStepRunner workflowStepRunner,
			final SetupKeyPairService setupKeyPairService,
			@Value("${sdm.big-integer-exponentiation-optimizer.block-width.step-wise.precompute}")
			final BigIntegersOptimizations.BlockWidth blockWidth,
			final VerificationCardSetService verificationCardSetService,
			final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final VerificationCardSetPreComputeService verificationCardSetPreComputeService) {
		this.workflowStepRunner = workflowStepRunner;
		this.setupKeyPairService = setupKeyPairService;
		this.blockWidth = blockWidth;
		this.verificationCardSetService = verificationCardSetService;
		this.bigIntegerExponentiationOptimizer = bigIntegerExponentiationOptimizer;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.verificationCardSetPreComputeService = verificationCardSetPreComputeService;
	}

	/**
	 * Implements the pre-compute process:
	 * <ul>
	 *     <li>update the ballots,</li>
	 *     <li>limit the number of values in the cache,</li>
	 *     <li>pre-compute the verification card sets.</li>
	 * </ul>
	 *
	 * @param electionEventId the election event id. Must be non-null and valid.
	 * @return true if the pre-computation process has been started, false if there is no verification card set ready to be pre-computed.
	 */
	public boolean preCompute(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Pre-computing the election event... [electionEventId: {}]", electionEventId);

		// Get parameters for optimizations.
		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = electionEventContextPayload.getSmallPrimes();
		final ElGamalMultiRecipientPublicKey setupPublicKey = setupKeyPairService.load(electionEventId).getPublicKey();

		// Verification card sets pre-computation.
		// Retrieve all verification card sets not yet pre-computed.
		final ImmutableList<VerificationCardSetEntity> verificationCardSets = verificationCardSetService.getVerificationCardSetsForPreComputation();

		if (verificationCardSets.isEmpty()) {
			LOGGER.info("No verification card set is ready to be pre-computed. Ignoring the request. [electionEventId: {}]", electionEventId);
			return false;
		}

		// Preparation work done before the actual pre-computation.
		final PreWorkflowTask<Void> preWorkflowTask = new PreWorkflowTask<>(
				() -> {
					addOptimizations(encryptionGroup, smallPrimes, setupPublicKey);
					return null;
				},
				throwable -> {
					// Reset the status to READY so the verification card sets can be pre-computed again after this failure.
					verificationCardSets.forEach(
							verificationCardSet -> verificationCardSetService.updateStatus(verificationCardSet.getVerificationCardSetId(),
									Status.READY));
					LOGGER.error("Pre-compute of election event failed. [electionEventId: {}]", electionEventId, throwable);
				}
		);

		final ImmutableList<WorkflowTask> workflowTasks = verificationCardSets.stream()
				.map(verificationCardSet ->
						new WorkflowTask(
								() -> performPreCompute(electionEventId, verificationCardSet.getVerificationCardSetId(),
										verificationCardSet.getBallotBoxEntity().getBallotBoxId()),
								() -> LOGGER.info("Pre-compute of verification card set successful. [electionEventId: {}, verificationCardSetId: {}]",
										electionEventId, verificationCardSet.getVerificationCardSetId()),
								throwable -> {
									// Reset the status to READY so the verification card set can be pre-computed again after this failure.
									verificationCardSetService.updateStatus(verificationCardSet.getVerificationCardSetId(), Status.READY);
									LOGGER.error("Pre-compute of verification card set failed. [electionEventId: {}, verificationCardSetId: {}]",
											electionEventId, verificationCardSet.getVerificationCardSetId(), throwable);
								}
						)
				)
				.collect(toImmutableList());

		workflowStepRunner.run(PRE_COMPUTE, preWorkflowTask, workflowTasks);

		return true;
	}

	private void addOptimizations(final GqGroup encryptionGroup, final GroupVector<PrimeGqElement, GqGroup> smallPrimes,
			final ElGamalMultiRecipientPublicKey setupPublicKey) {

		LOGGER.debug("Preparing pre-compute fixed-base optimizations if supported...");

		final Instant startTime = Instant.now();
		// The protocol ensures that the size of small primes is bigger or equal to the size of the setup public key.
		IntStream.range(0, setupPublicKey.size())
				.forEach(i -> {
					bigIntegerExponentiationOptimizer.addOptimization(smallPrimes.get(i), encryptionGroup, blockWidth);
					bigIntegerExponentiationOptimizer.addOptimization(setupPublicKey.get(i), encryptionGroup, blockWidth);
				});
		final Instant endTime = Instant.now();

		LOGGER.info("Prepared pre-compute fixed-base optimizations if supported. [durationInMilliseconds: {}]",
				Duration.between(startTime, endTime).toMillis());
	}

	private void performPreCompute(final String electionEventId, final String verificationCardSetId, final String ballotBoxId) {
		// Construct the matching verification card set context.
		final PrecomputeContext precomputeContext = new PrecomputeContext(electionEventId, ballotBoxId, verificationCardSetId);

		verificationCardSetPreComputeService.preComputeVerificationCardSet(precomputeContext);
	}
}
