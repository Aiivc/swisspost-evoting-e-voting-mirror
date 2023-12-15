/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.repository.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.service.BaseVotingCardSetService;
import ch.post.it.evoting.securedatamanager.shared.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.WebClientFactory;

import reactor.core.publisher.Flux;

/**
 * This is an application service that deals with the computation of voting card data.
 */
@Service
public class VotingCardSetComputationService extends BaseVotingCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetComputationService.class);

	private final ExecutorService executorService;
	private final WebClientFactory webClientFactory;
	private final IdleStatusService idleStatusService;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService;
	private final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;

	@Value("${compute.max-request-size}")
	private long maxRequestBodySize;

	public VotingCardSetComputationService(
			final ExecutorService executorService,
			final WebClientFactory webClientFactory,
			final IdleStatusService idleStatusService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository) {
		this.executorService = executorService;
		this.webClientFactory = webClientFactory;
		this.idleStatusService = idleStatusService;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.encryptedLongReturnCodeSharesService = encryptedLongReturnCodeSharesService;
		this.setupComponentVerificationDataPayloadFileRepository = setupComponentVerificationDataPayloadFileRepository;
	}

	/**
	 * Computes the voting card sets.
	 *
	 * @param electionEventId the identifier of the election event.
	 */
	public void computeVotingCardSets(final String electionEventId) {
		validateUUID(electionEventId);

		final List<String> votingCardSetIds = votingCardSetRepository.findAllVotingCardSetIdsByStatus(electionEventId, Status.PRECOMPUTED);

		// If there are no voting card sets to compute, do nothing.
		if (votingCardSetIds.isEmpty()) {
			LOGGER.info("No voting card sets found to compute. [electionEventId: {}}", electionEventId);
			return;
		}
		LOGGER.info("Found voting card sets to compute. [electionEventId: {}, amount: {}]", electionEventId, votingCardSetIds.size());

		// Run the computations asynchronously.
		final List<CompletableFuture<Void>> computeFutures = votingCardSetIds.stream()
				// Prepare the computation tasks.
				.map(votingCardSetId -> (Runnable) () -> {
					try {
						computeVotingCardSet(electionEventId, votingCardSetId);
					} catch (final InvalidStatusTransitionException e) {
						throw new IllegalStateException(
								String.format(
										"Error trying to set voting card set status to computing. [electionEventId: %s, votingCardSetId: %s]",
										electionEventId, votingCardSetId), e);
					} catch (final ResourceNotFoundException e) {
						throw new IllegalStateException(
								String.format("Failed to start computation of voting card set. [electionEventId: %s, votingCardSetId: %s]",
										electionEventId, votingCardSetId), e);
					}
				})
				// Run the computation tasks.
				.map(computationTask -> CompletableFuture.runAsync(computationTask, executorService))
				.toList();

		// Create new CompletableFuture with all computation futures and wait for all computation tasks to complete, normally or exceptionally.
		try {
			CompletableFuture.allOf(computeFutures.toArray(new CompletableFuture[] {})).join();
		} catch (final CompletionException e) {
			// The CompletableFuture.allOf completes exceptionally if at least one computeFuture completes exceptionally.
			throw new IllegalStateException(String.format("Some of the computations failed. [electionEventId: %s]", electionEventId), e);
		}
	}

	private void computeVotingCardSet(final String electionEventId, final String votingCardSetId)
			throws ResourceNotFoundException, InvalidStatusTransitionException {

		if (!idleStatusService.getIdLock(votingCardSetId)) {
			return;
		}

		try {
			final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);

			computeVerificationCardSet(electionEventId, verificationCardSetId, votingCardSetId);
		} finally {
			idleStatusService.freeIdLock(votingCardSetId);
		}
	}

	private void computeVerificationCardSet(final String electionEventId, final String verificationCardSetId, final String votingCardSetId)
			throws ResourceNotFoundException, InvalidStatusTransitionException {

		LOGGER.debug("Starting computation of voting card set... [electionEventId: {}, verificationCardSetId: {}, votingCardSetId: {}]",
				electionEventId, verificationCardSetId, votingCardSetId);

		final Status fromStatus = Status.PRECOMPUTED;
		final Status toStatus = Status.COMPUTING;
		checkVotingCardSetStatusTransition(electionEventId, votingCardSetId, fromStatus, toStatus);

		final int chunkCount = setupComponentVerificationDataPayloadFileRepository.getCount(electionEventId, verificationCardSetId);
		checkState(chunkCount > 0, "No chunk found for computation. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
				verificationCardSetId);

		final List<Integer> queuedChunkIds = getQueuedComputeChunkIds(electionEventId, verificationCardSetId);
		if (!queuedChunkIds.isEmpty()) {
			final String queuedChunkIdsString = queuedChunkIds.stream().map(Object::toString).collect(Collectors.joining(","));
			LOGGER.warn(
					"Ignoring some chunks as they were already queued for computation. [electionEventId: {}, verificationCardSetId: {}, chunkIds: {}]",
					electionEventId, verificationCardSetId, queuedChunkIdsString);
		}

		final AtomicLong consumedBytes = new AtomicLong(0);

		// Send for processing.
		Flux.range(0, chunkCount)
				.filter(chunkId -> !queuedChunkIds.contains(chunkId))
				.parallel()
				.map(chunkId -> setupComponentVerificationDataPayloadFileRepository.retrieve(electionEventId, verificationCardSetId, chunkId))
				.sequential()
				.transform(flux -> splitFluxBySize(flux, consumedBytes, maxRequestBodySize))
				.doOnNext(list -> encryptedLongReturnCodeSharesService.computeGenEncLongCodeShares(electionEventId, verificationCardSetId, list))
				.then()
				.block();

		// All chunks have been sent, update status.
		configurationEntityStatusService.update(toStatus.name(), votingCardSetId, votingCardSetRepository);
		LOGGER.info("Computation of voting card set {} started", votingCardSetId);
	}

	private List<Integer> getQueuedComputeChunkIds(final String electionEventId, final String verificationCardSetId) {
		final List<Integer> queuedComputeChunkIds = webClientFactory.getWebClient(
						String.format("Request for queued compute chunk ids unsuccessful. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
								verificationCardSetId))
				.get()
				.uri(uriBuilder -> uriBuilder.path(
								"/api/v1/configuration/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/queuedcomputechunkids")
						.build(electionEventId, verificationCardSetId))
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.bodyToFlux(Integer.class)
				.collectList()
				.block();

		checkState(Objects.nonNull(queuedComputeChunkIds),
				"Queued compute chunk ids cannot be null. [electionEventId: %s, verificationCardSetId: %s]", electionEventId, verificationCardSetId);

		return queuedComputeChunkIds;
	}

	private Flux<List<SetupComponentVerificationDataPayload>> splitFluxBySize(final Flux<SetupComponentVerificationDataPayload> flux,
			final AtomicLong consumedBytes, final long maxSize) {
		return flux.bufferUntil(payload -> {
			final long payloadSize = setupComponentVerificationDataPayloadFileRepository.getPayloadSize(payload.getElectionEventId(),
					payload.getVerificationCardSetId());
			final long actualConsumption = consumedBytes.addAndGet(payloadSize);
			if (actualConsumption > maxSize) {
				LOGGER.debug("size limit reached, cutting the flux before this element [actualConsumption: {}, limit: {}]", actualConsumption,
						maxSize);
				consumedBytes.set(payloadSize);
				return true;
			}
			return false;
		}, true);
	}

}
