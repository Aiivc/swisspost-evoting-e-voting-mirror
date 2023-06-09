/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmonline.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayloadChunks;
import ch.post.it.evoting.securedatamanager.commons.ChunkedRequestBodyCreator;
import ch.post.it.evoting.securedatamanager.commons.RemoteService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.VoteVerificationClient;

import okhttp3.RequestBody;

@Repository
public class SetupComponentCMTablePayloadUploadRepository {
	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentCMTablePayloadUploadRepository.class);

	private final ObjectMapper objectMapper;
	private final VoteVerificationClient voteVerificationClient;

	private final boolean isVotingPortalEnabled;

	public SetupComponentCMTablePayloadUploadRepository(
			final ObjectMapper objectMapper,
			final VoteVerificationClient voteVerificationClient,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {
		this.objectMapper = objectMapper;
		this.voteVerificationClient = voteVerificationClient;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Uploads the setup component CMTable payload to the vote verification.
	 *
	 * @param electionEventId                    the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId              the verification card set id. Must be non-null and a valid UUID.
	 * @param setupComponentCMTablePayloadChunks the list of {@link SetupComponentCMTablePayload} to upload. Must be non-null.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 */
	public void uploadReturnCodesMappingTable(final String electionEventId, final String verificationCardSetId,
			final SetupComponentCMTablePayloadChunks setupComponentCMTablePayloadChunks) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkNotNull(setupComponentCMTablePayloadChunks);
		checkState(isVotingPortalEnabled, "The voting-portal connection is not enabled.");

		setupComponentCMTablePayloadChunks.payloads().stream()
				.parallel()
				.forEach(setupComponentCMTablePayload -> {
					final int chunkId = setupComponentCMTablePayload.getChunkId();
					LOGGER.debug("Uploading CMTable chunk. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
							electionEventId, verificationCardSetId, chunkId);

					final byte[] setupComponentCMTablePayloadBytes;
					try {
						setupComponentCMTablePayloadBytes = objectMapper.writeValueAsBytes(setupComponentCMTablePayload);
					} catch (final JsonProcessingException e) {
						throw new UncheckedIOException(
								String.format(
										"Failed to serialize SetupComponentCMTablePayload. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
										electionEventId, verificationCardSetId, chunkId), e);
					}
					final RequestBody requestBody = ChunkedRequestBodyCreator.forJsonPayload(setupComponentCMTablePayloadBytes);

					RemoteService.call(
									voteVerificationClient.saveReturnCodeMappingTable(electionEventId, verificationCardSetId, chunkId, requestBody))
							.networkErrorMessage("Failed to communicate with vote verification.")
							.unsuccessfulResponseErrorMessage(
									"Request for uploading setup component CMTable payloads failed. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
									electionEventId, verificationCardSetId, chunkId)
							.execute();
				});

		LOGGER.info("Successfully uploaded setup component CMTable payloads. [electionEventId: {}, verificationCardSetId: {}, chunkCount: {}]",
				electionEventId, verificationCardSetId, setupComponentCMTablePayloadChunks.getChunkCount());
	}

}
