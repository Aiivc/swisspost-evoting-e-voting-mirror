/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;
import static java.lang.Integer.min;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenVerDatOutput;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.domain.VerificationCardSet;
import ch.post.it.evoting.securedatamanager.shared.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.service.BaseVotingCardSetService;
import ch.post.it.evoting.securedatamanager.shared.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;

/**
 * Service that deals with the pre-computation of voting card sets.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class VotingCardSetPrecomputationService extends BaseVotingCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetPrecomputationService.class);

	private final ExecutorService executorService;
	private final GenVerDatService genVerDatService;
	private final IdleStatusService idleStatusService;
	private final ElectionEventService electionEventService;
	private final BallotBoxService ballotBoxService;
	private final SetupKeyPairService setupKeyPairService;
	private final EncryptionParametersConfigService encryptionParametersConfigService;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final VotingCardSetPrecomputationPersistenceService votingCardSetPrecomputationPersistenceService;

	@Value("${genVerDatCacheSize}")
	private int maxCacheSize;

	@Autowired
	public VotingCardSetPrecomputationService(
			final ExecutorService executorService,
			final GenVerDatService genVerDatService,
			final IdleStatusService idleStatusService,
			final ElectionEventService electionEventService,
			final BallotBoxService ballotBoxService,
			final SetupKeyPairService setupKeyPairService,
			final EncryptionParametersConfigService encryptionParametersConfigService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final VotingCardSetPrecomputationPersistenceService votingCardSetPrecomputationPersistenceService) {
		this.executorService = executorService;
		this.genVerDatService = genVerDatService;
		this.idleStatusService = idleStatusService;
		this.electionEventService = electionEventService;
		this.ballotBoxService = ballotBoxService;
		this.setupKeyPairService = setupKeyPairService;
		this.encryptionParametersConfigService = encryptionParametersConfigService;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.votingCardSetPrecomputationPersistenceService = votingCardSetPrecomputationPersistenceService;
	}

	public void precomputeVotingCardSets(final String electionEventId, final String adminBoardId) {
		validateUUID(electionEventId);
		validateUUID(adminBoardId);

		// Retrieve all voting card sets not yet pre-computed.
		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId, Status.LOCKED);

		// If there are no voting card sets to pre-compute, do nothing.
		if (votingCardSetIds.isEmpty()) {
			LOGGER.info("No voting card sets to pre-compute. [electionEventId: {}}", electionEventId);
			return;
		}
		LOGGER.info("Found voting card sets to pre-compute. [electionEventId: {}, amount: {}]", electionEventId, votingCardSetIds.size());

		// Get the encryption parameters' encryption group and small primes.
		final GqGroup encryptionGroup = encryptionParametersConfigService.loadEncryptionGroup(electionEventId);
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = encryptionParametersConfigService.loadSmallPrimes(electionEventId);

		// Get the setup public key
		final ElGamalMultiRecipientPublicKey setupPublicKey = setupKeyPairService.load(electionEventId).getPublicKey();
		checkState(encryptionGroup.equals(setupPublicKey.getGroup()), "The setup public key's group must be equal to the encryption group.");

		// Add to the GMP cache the fixed-base exponentiation.
		prepareFixedBaseOptimizations(encryptionGroup, setupPublicKey, smallPrimes);

		// Run the pre-computations asynchronously.
		final List<CompletableFuture<Void>> precomputeFutures = votingCardSetIds.stream()
				// Prepare the pre-computation tasks.
				.map(votingCardSetId -> (Runnable) () -> {
					try {
						precomputeVotingCardSet(votingCardSetId, electionEventId, adminBoardId);
					} catch (final InvalidStatusTransitionException e) {
						throw new IllegalStateException(
								String.format(
										"Error trying to set voting card set status to precomputed. [electionEventId: %s, votingCardSetId: %s]",
										electionEventId, votingCardSetId), e);
					} catch (final ResourceNotFoundException e) {
						throw new IllegalStateException(
								String.format("Failed to pre-compute voting card set. [electionEventId: %s, votingCardSetId: %s]",
										electionEventId, votingCardSetId), e);
					}
				})
				// Run the pre-computation tasks.
				.map(preComputationTask -> CompletableFuture.runAsync(preComputationTask, executorService))
				.toList();

		// Create new CompletableFuture with all pre-computation futures and wait for all pre-computation tasks to complete, normally or exceptionally.
		try {
			CompletableFuture.allOf(precomputeFutures.toArray(new CompletableFuture[] {})).join();
		} catch (final CompletionException e) {
			// The CompletableFuture.allOf completes exceptionally if at least one precomputeFuture completes exceptionally.
			throw new IllegalStateException(String.format("Some of the pre-computations failed. [electionEventId: %s]", electionEventId), e);
		}
	}

	/**
	 * Pre-compute a voting card set.
	 *
	 * @throws InvalidStatusTransitionException If the original status does not allow pre-computing
	 */
	@VisibleForTesting
	void precomputeVotingCardSet(final String votingCardSetId, final String electionEventId, final String adminBoardId)
			throws ResourceNotFoundException, InvalidStatusTransitionException {

		validateUUID(votingCardSetId);
		validateUUID(electionEventId);

		if (!idleStatusService.getIdLock(votingCardSetId)) {
			return;
		}

		try {
			// Construct the matching verification card set context.
			final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);
			final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);

			final VerificationCardSet precomputeContext = new VerificationCardSet(electionEventId, ballotBoxId, votingCardSetId,
					verificationCardSetId, adminBoardId);

			precomputeVerificationCardSet(precomputeContext);
		} finally {
			idleStatusService.freeIdLock(votingCardSetId);
		}
	}

	private void precomputeVerificationCardSet(final VerificationCardSet precomputeContext)
			throws ResourceNotFoundException, InvalidStatusTransitionException {
		final String electionEventId = precomputeContext.electionEventId();
		final String verificationCardSetId = precomputeContext.verificationCardSetId();
		final String votingCardSetId = precomputeContext.votingCardSetId();

		checkArgument(electionEventService.exists(electionEventId), "The election event id of the given context does not exist.");

		LOGGER.debug("Starting pre-computation of voting card set... [electionEventId: {}, verificationCardSetId: {}, votingCardSetId: {}]",
				electionEventId, verificationCardSetId, votingCardSetId);

		final Status fromStatus = Status.LOCKED;
		final Status toStatus = Status.PRECOMPUTED;
		checkVotingCardSetStatusTransition(electionEventId, votingCardSetId, fromStatus, toStatus);

		final int numberOfVotingCardsToGenerate = votingCardSetRepository.getNumberOfVotingCards(electionEventId, votingCardSetId);
		LOGGER.debug(
				"Generating voting cards... [numberOfVotingCardsToGenerate: {}, electionEventId: {}, verificationCardSetId: {}, votingCardSetId: {}]",
				numberOfVotingCardsToGenerate, electionEventId, verificationCardSetId, votingCardSetId);

		final List<GenVerDatOutput> genVerDatOutputs = genVerDatService.genVerDat(precomputeContext, numberOfVotingCardsToGenerate);

		final GqGroup encryptionGroup = encryptionParametersConfigService.loadEncryptionGroup(precomputeContext.electionEventId());
		checkState(genVerDatOutputs.stream().parallel().map(GenVerDatOutput::getGroup).allMatch(group -> group.equals(encryptionGroup)),
				"The group from the GenVerDat outputs does not correspond to the encryption group.");

		final String ballotBoxesByElectionEvent = ballotBoxService.listByElectionEvent(electionEventId);
		final String ballotId = ballotBoxService.getBallotId(precomputeContext.ballotBoxId());
		final String ballotAlias = ballotBoxService.listAliases(ballotId).get(0);

		// Build and persist payloads to request the return code generation (choice return codes and vote cast return code) from the control components.
		votingCardSetPrecomputationPersistenceService.persistPrecomputationPayloads(precomputeContext, genVerDatOutputs, ballotId, ballotAlias,
				ballotBoxesByElectionEvent);

		LOGGER.info("Successfully generated voting cards. [numberGenerated: {}, electionEventId: {}, verificationCardSetId: {}, votingCardSetId: {}]",
				numberOfVotingCardsToGenerate, electionEventId, verificationCardSetId, votingCardSetId);

		// Update the voting card set status to 'pre-computed'.
		configurationEntityStatusService.update(toStatus.name(), votingCardSetId, votingCardSetRepository);
		LOGGER.info("Updated voting card set status to pre-computed. [electionEventId: {}, verificationCardSetId: {}, votingCardSetId: {}]",
				electionEventId, verificationCardSetId, votingCardSetId);
	}

	/**
	 * We limit the number of elements saved in the cache.
	 * <p>
	 * Let k=min(numberOfSmallPrimes, cacheSize / 2) and l=min(setupPublicKeyLength, k). We save the first k small primes and the first l setup public
	 * key's elements. The cache will have a total of k+l elements.
	 * </p>
	 */
	private void prepareFixedBaseOptimizations(final GqGroup encryptionGroup, final ElGamalMultiRecipientPublicKey setupPublicKey,
			final GroupVector<PrimeGqElement, GqGroup> smallPrimes) {
		final int numberOfSmallPrimesSaved = min(smallPrimes.size(), maxCacheSize / 2);
		final int numberOfSetupPublicKeyElementsSaved = min(setupPublicKey.size(), numberOfSmallPrimesSaved);

		LOGGER.debug(
				"Preparing for fixed-base optimizations if supported. [cacheSize: {}, numberOfSmallPrimesSaved: {}, numberOfSetupPublicKeyElementsSaved: {}]",
				maxCacheSize, numberOfSmallPrimesSaved, numberOfSetupPublicKeyElementsSaved);

		IntStream.range(0, numberOfSmallPrimesSaved)
				.parallel()
				.forEach(i -> BigIntegersOptimizations.prepareFixedBaseOptimizations(smallPrimes.get(i).getValue(), encryptionGroup.getP()));
		IntStream.range(0, numberOfSetupPublicKeyElementsSaved)
				.parallel()
				.forEach(i -> BigIntegersOptimizations.prepareFixedBaseOptimizations(setupPublicKey.get(i).getValue(), encryptionGroup.getP()));

		LOGGER.info(
				"Prepared fixed-base optimizations if supported. [cacheSize: {}, numberOfSmallPrimesSaved: {}, numberOfSetupPublicKeyElementsSaved: {}]",
				maxCacheSize, numberOfSmallPrimesSaved, numberOfSetupPublicKeyElementsSaved);
	}
}

