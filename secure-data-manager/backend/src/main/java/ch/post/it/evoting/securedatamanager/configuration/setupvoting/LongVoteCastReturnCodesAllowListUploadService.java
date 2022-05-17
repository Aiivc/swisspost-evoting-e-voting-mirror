/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.MessageBrokerOrchestratorClient;

@Service
public class LongVoteCastReturnCodesAllowListUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListUploadService.class);

	private final LongVoteCastReturnCodesAllowListPayloadService longVoteCastReturnCodesAllowListPayloadService;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;

	public LongVoteCastReturnCodesAllowListUploadService(
			final LongVoteCastReturnCodesAllowListPayloadService longVoteCastReturnCodesAllowListPayloadService,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient) {
		this.longVoteCastReturnCodesAllowListPayloadService = longVoteCastReturnCodesAllowListPayloadService;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
	}

	/**
	 * Uploads the long vote cast return codes allow list payload corresponding to the given election event id and verification card set id to the
	 * control components through the message broker orchestrator. If the election event id is empty, the upload is not done.
	 *
	 * @param electionEventId       the election event id. Must be non-null. If the election event id is not empty, it must be a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if {@code electionEventId} or {@code verificationCardSetId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not empty and not a valid UUID or if {@code verificationCardSetId} is not a
	 *                                   valid UUID.
	 */
	public void upload(final String electionEventId, final String verificationCardSetId) {
		checkNotNull(electionEventId);
		if (StringUtils.isBlank(electionEventId)) {
			LOGGER.info(
					"Blank election event id input for long vote cast return codes allow list payload upload request. Returning without uploading.");
			return;
		}

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		LOGGER.info("Uploading long vote cast return codes allow list payload... [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		final Optional<LongVoteCastReturnCodesAllowListPayload> optionalLongVoteCastReturnCodesAllowListPayload =
				longVoteCastReturnCodesAllowListPayloadService.load(electionEventId, verificationCardSetId);

		if (!optionalLongVoteCastReturnCodesAllowListPayload.isPresent()) {
			LOGGER.warn(
					"Long vote cast return codes allow list payload is not present. Returning without uploading. [electionEventId: {}, verificationCardSetId: {}].",
					electionEventId, verificationCardSetId);
			return;
		}

		final boolean isUploaded = uploadLongVoteCastReturnCodesAllowListPayload(optionalLongVoteCastReturnCodesAllowListPayload.get());

		if (!isUploaded) {
			throw new IllegalStateException(String.format(
					"Request for uploading long vote cast return codes allow list failed. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId));
		}

		LOGGER.info("Successfully uploaded long vote cast return codes allow list payload. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);
	}

	private boolean uploadLongVoteCastReturnCodesAllowListPayload(
			final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload) {
		final String electionEventId = longVoteCastReturnCodesAllowListPayload.getElectionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesAllowListPayload.getVerificationCardSetId();

		final retrofit2.Response<Void> response;
		try {
			response = messageBrokerOrchestratorClient.uploadLongVoteCastReturnCodesAllowList(electionEventId, verificationCardSetId,
					longVoteCastReturnCodesAllowListPayload).execute();
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to communicate with message broker orchestrator.", e);
		}

		return response.isSuccessful();
	}

}
