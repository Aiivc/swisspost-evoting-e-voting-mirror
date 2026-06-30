/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.precompute;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_COMPUTE;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizationsCacheKey;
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
import ch.post.it.evoting.securedatamanager.shared.workflow.PostWorkflowTask;
import ch.post.it.evoting.securedatamanager.shared.workflow.PreWorkflowTask;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@Service
@ConditionalOnProperty("role.isSetup")
public class PreComputeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PreComputeService.class);

	private final WorkflowStepRunner workflowStepRunner;
	private final SetupKeyPairService setupKeyPairService;
	private final BigIntegersOptimizations.BlockWidth desiredBlockWidth;
	private final VerificationCardSetService verificationCardSetService;
	private final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final VerificationCardSetPreComputeService verificationCardSetPreComputeService;

	public PreComputeService(
			final WorkflowStepRunner workflowStepRunner,
			final SetupKeyPairService setupKeyPairService,
			@Value("${sdm.process.precompute.fixed-based-optimisation.block-width}")
			final BigIntegersOptimizations.BlockWidth desiredBlockWidth,
			final VerificationCardSetService verificationCardSetService,
			final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final VerificationCardSetPreComputeService verificationCardSetPreComputeService) {
		this.workflowStepRunner = workflowStepRunner;
		this.setupKeyPairService = setupKeyPairService;
		this.desiredBlockWidth = desiredBlockWidth;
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
	 */
	public void preCompute(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Pre-computing the election event... [electionEventId: {}]", electionEventId);

		// Get values for fixed-base optimizations.
		final PreComputeCacheKeys preComputeCacheKeys = getPreComputeCacheKeys(electionEventId, desiredBlockWidth);

		// Preparation work done before the actual pre-computation.
		final PreWorkflowTask<Void> preWorkflowTask = new PreWorkflowTask<>(() -> {
			performPreWorkflowTask(preComputeCacheKeys, desiredBlockWidth);
			return null;
		});

		// Verification card sets pre-computation.
		// Retrieve all verification card sets not yet pre-computed.
		final ImmutableList<VerificationCardSetEntity> verificationCardSets = verificationCardSetService.getVerificationCardSets(Status.READY);

		final ImmutableList<WorkflowTask> workflowTasks = verificationCardSets.stream()
				.map(verificationCardSet ->
						new WorkflowTask(
								() -> performPreCompute(electionEventId, verificationCardSet.getVerificationCardSetId(),
										verificationCardSet.getBallotBoxEntity().getBallotBoxId()),
								() -> LOGGER.info("Pre-compute of verification card set successful. [electionEventId: {}, verificationCardSetId: {}]",
										electionEventId, verificationCardSet.getVerificationCardSetId()),
								throwable -> LOGGER.error(
										"Pre-compute of verification card set failed. [electionEventId: {}, verificationCardSetId: {}]",
										electionEventId, verificationCardSet.getVerificationCardSetId(), throwable)
						)
				)
				.collect(toImmutableList());

		final PostWorkflowTask postWorkflowTask = new PostWorkflowTask(() -> performPostWorkflowTask(preComputeCacheKeys));

		workflowStepRunner.run(PRE_COMPUTE, preWorkflowTask, workflowTasks, postWorkflowTask);
	}

	private void performPreWorkflowTask(final PreComputeCacheKeys preComputeCacheKeys, final BigIntegersOptimizations.BlockWidth desiredBlockWidth) {

		if (Objects.isNull(preComputeCacheKeys)) {
			return;
		}

		final Duration duration = Duration.ofMinutes(120);

		final Instant startTime = Instant.now();
		IntStream.range(0, preComputeCacheKeys.setupPublicKeyCacheKeys.size())
				.forEach(i -> {
					bigIntegerExponentiationOptimizer.putInCache(preComputeCacheKeys.smallPrimesCacheKeys().get(i), duration, desiredBlockWidth);
					bigIntegerExponentiationOptimizer.putInCache(preComputeCacheKeys.setupPublicKeyCacheKeys().get(i), duration, desiredBlockWidth);
				});
		IntStream.range(preComputeCacheKeys.setupPublicKeyCacheKeys.size(), preComputeCacheKeys.smallPrimesCacheKeys.size())
				.forEach(i -> bigIntegerExponentiationOptimizer.putInCache(preComputeCacheKeys.smallPrimesCacheKeys().get(i), duration,
						desiredBlockWidth));
		final Instant endTime = Instant.now();

		LOGGER.info("Prepared pre-compute fixed-base optimizations if supported. [durationInMilliseconds: {}]",
				Duration.between(startTime, endTime).toMillis());
	}

	private void performPreCompute(final String electionEventId, final String verificationCardSetId, final String ballotBoxId) {
		// Construct the matching verification card set context.
		final PrecomputeContext precomputeContext = new PrecomputeContext(electionEventId, ballotBoxId, verificationCardSetId);

		verificationCardSetPreComputeService.preComputeVerificationCardSet(precomputeContext);
	}

	private void performPostWorkflowTask(final PreComputeCacheKeys preComputeCacheKeys) {

		if (Objects.isNull(preComputeCacheKeys)) {
			return;
		}

		final Instant startTime = Instant.now();
		preComputeCacheKeys.smallPrimesCacheKeys().stream().forEach(bigIntegerExponentiationOptimizer::removeFromCache);
		preComputeCacheKeys.setupPublicKeyCacheKeys().stream().forEach(bigIntegerExponentiationOptimizer::removeFromCache);
		final Instant endTime = Instant.now();

		LOGGER.info("Cleaned pre-compute fixed-base optimizations if supported. [durationInMilliseconds: {}]",
				Duration.between(startTime, endTime).toMillis());
	}

	private PreComputeCacheKeys getPreComputeCacheKeys(final String electionEventId, final BigIntegersOptimizations.BlockWidth desiredBlockWidth) {

		final long numberOfPreComputeCacheKeys = bigIntegerExponentiationOptimizer.calculatePossibleNumberOfCacheKeys(desiredBlockWidth);
		if (numberOfPreComputeCacheKeys == 0) {
			return null;
		}

		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadService.load(electionEventId);
		final GqGroup encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = electionEventContextPayload.getSmallPrimes();
		final ElGamalMultiRecipientPublicKey setupPublicKey = setupKeyPairService.load(electionEventId).getPublicKey();

		final long numberOfSetupPublicKeyElements =
				setupPublicKey.size() < numberOfPreComputeCacheKeys / 2 ? setupPublicKey.size() : numberOfPreComputeCacheKeys / 2;
		final long numberOfSmallPrimes = numberOfPreComputeCacheKeys - numberOfSetupPublicKeyElements;

		LOGGER.debug("Preparing pre-compute fixed-base optimizations if supported... [ numberOfSetupPublicKeyElements: {}, numberOfSmallPrimes: {}]",
				numberOfSetupPublicKeyElements, numberOfSmallPrimes);

		return new PreComputeCacheKeys(
				smallPrimes.stream()
						.limit(numberOfSetupPublicKeyElements)
						.map(smallPrime -> new BigIntegersOptimizationsCacheKey(smallPrime.getValue(), encryptionGroup.getP()))
						.collect(toImmutableList()),
				setupPublicKey.stream()
						.limit(numberOfSmallPrimes)
						.map(setupPublicKeyElement -> new BigIntegersOptimizationsCacheKey(setupPublicKeyElement.getValue(), encryptionGroup.getP()))
						.collect(toImmutableList())
		);
	}

	private record PreComputeCacheKeys(ImmutableList<BigIntegersOptimizationsCacheKey> smallPrimesCacheKeys,
	                                   ImmutableList<BigIntegersOptimizationsCacheKey> setupPublicKeyCacheKeys) {
	}

}
