/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmonline.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.setupvoting.ComputingStatus;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.securedatamanager.sdmcommon.BaseVotingCardSetService;
import ch.post.it.evoting.securedatamanager.sdmcommon.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.sdmcommon.IdleStatusService;
import ch.post.it.evoting.securedatamanager.sdmcommon.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.sdmcommon.infrastructure.WebClientFactory;
import ch.post.it.evoting.securedatamanager.sdmcommon.status.InvalidStatusTransitionException;

import reactor.core.publisher.Flux;

/**
 * This is an application service that deals with the computation of voting card data.
 */
@Service
public class VotingCardSetComputationService extends BaseVotingCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetComputationService.class);

	private final IdleStatusService idleStatusService;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService;
	private final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;
	private final WebClientFactory webClientFactory;

	@Value("${compute.max-request-size}")
	private long maxRequestBodySize;

	public VotingCardSetComputationService(final IdleStatusService idleStatusService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository,
			final WebClientFactory webClientFactory) {
		this.idleStatusService = idleStatusService;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.encryptedLongReturnCodeSharesService = encryptedLongReturnCodeSharesService;
		this.setupComponentVerificationDataPayloadFileRepository = setupComponentVerificationDataPayloadFileRepository;
		this.webClientFactory = webClientFactory;
	}

	/**
	 * Compute a voting card set.
	 *
	 * @param votingCardSetId the identifier of the voting card set
	 * @param electionEventId the identifier of the election event
	 * @throws InvalidStatusTransitionException if the original status does not allow computing
	 */
	public void compute(final String votingCardSetId, final String electionEventId)
			throws InvalidStatusTransitionException {

		if (!idleStatusService.getIdLock(votingCardSetId)) {
			return;
		}

		try {
			LOGGER.info("Starting computation of voting card set {}...", votingCardSetId);

			validateUUID(votingCardSetId);
			validateUUID(electionEventId);

			final ComputingStatus toStatus = ComputingStatus.COMPUTING;

			final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);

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

		} finally {
			idleStatusService.freeIdLock(votingCardSetId);
		}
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
}
