/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.online.FluxSplitter.splitFluxBySize;

import java.util.function.LongSupplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentCMTablePayloadService;

/**
 * Service which uploads setup component CMTable payload files to the voter portal.
 */
@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class UploadReturnCodesMappingTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(UploadReturnCodesMappingTableService.class);

	private final long maxRequestBodySize;
	private final SetupComponentCMTablePayloadService setupComponentCMTablePayloadService;
	private final UploadReturnCodesMappingTableRepository uploadReturnCodesMappingTableRepository;

	public UploadReturnCodesMappingTableService(
			@Value("${sdm.process.upload.max-request-size}")
			final long maxRequestBodySize,
			final SetupComponentCMTablePayloadService setupComponentCMTablePayloadService,
			final UploadReturnCodesMappingTableRepository uploadReturnCodesMappingTableRepository) {
		this.maxRequestBodySize = maxRequestBodySize;
		this.setupComponentCMTablePayloadService = setupComponentCMTablePayloadService;
		this.uploadReturnCodesMappingTableRepository = uploadReturnCodesMappingTableRepository;
	}

	/**
	 * Uploads the available return codes mapping tables to the voter portal.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 */
	public void upload(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final int chunkCount = setupComponentCMTablePayloadService.getChunkCount(electionEventId, verificationCardSetId);

		LOGGER.debug("Uploading setup component CMTable payloads... [electionEventId: {}, verificationCardSetId: {}, chunkCount: {}]",
				electionEventId, verificationCardSetId, chunkCount);

		final LongSupplier setupComponentCMTablePayloadSizeSupplier = () -> setupComponentCMTablePayloadService.getPayloadSize(electionEventId,
				verificationCardSetId);

		Flux.range(0, chunkCount)
				.transform(flux -> splitFluxBySize(flux, setupComponentCMTablePayloadSizeSupplier, maxRequestBodySize))
				.publishOn(Schedulers.boundedElastic())
				.flatMap(chunkIdList ->
						Flux.fromIterable(chunkIdList)
								.publishOn(Schedulers.boundedElastic())
								.map(chunkId -> setupComponentCMTablePayloadService.load(electionEventId, verificationCardSetId, chunkId))
								.collect(toImmutableList())
				)
				.doOnNext(
						list -> {
							uploadReturnCodesMappingTableRepository.upload(electionEventId, verificationCardSetId, list);

							LOGGER.info(
									"Upload of batch started. [electionEventId: {}, verificationCardSetId: {}, batchSize: {}]", electionEventId,
									verificationCardSetId, list.size());
						})
				.doOnComplete(() ->
						// All chunks have been sent.
						LOGGER.info(
								"Successfully uploaded setup component CMTable payloads. [electionEventId: {}, verificationCardSetId: {}, chunkCount: {}]",
								electionEventId, verificationCardSetId, chunkCount))
				.blockLast();
	}

}
