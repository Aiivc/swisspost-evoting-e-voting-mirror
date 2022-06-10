/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import static ch.post.it.evoting.cryptolib.commons.validations.Validate.validateUUID;

import java.io.IOException;
import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.PayloadStorageException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.SetupComponentVerificationDataPayloadFileSystemRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;

/**
 * This is an application service that deals with the computation of voting card data.
 */
@Service
@ConditionalOnProperty("role.isConfig")
public class VotingCardSetComputationService extends BaseVotingCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetComputationService.class);

	@Autowired
	IdleStatusService idleStatusService;

	@Autowired
	private ConfigurationEntityStatusService configurationEntityStatusService;

	@Autowired
	private VotingCardSetChoiceCodesService votingCardSetChoiceCodesService;

	@Autowired
	private SetupComponentVerificationDataPayloadFileSystemRepository setupComponentVerificationDataPayloadFileSystemRepository;

	@Autowired
	@Qualifier("keystoreServiceSdmConfig")
	private SignatureKeystoreService<Alias> signatureKeystoreService;

	/**
	 * Compute a voting card set.
	 *
	 * @param votingCardSetId the identifier of the voting card set
	 * @param electionEventId the identifier of the election event
	 * @throws ResourceNotFoundException
	 * @throws InvalidStatusTransitionException if the original status does not allow computing
	 * @throws JsonProcessingException
	 * @throws PayloadStorageException          if the payload could not be store
	 * @throws SignatureException               if the payload signature could not be verified
	 */
	public void compute(final String votingCardSetId, final String electionEventId)
			throws ResourceNotFoundException, InvalidStatusTransitionException, IOException, PayloadStorageException, SignatureException {

		if (!idleStatusService.getIdLock(votingCardSetId)) {
			return;
		}

		LOGGER.info("Starting computation of voting card set {}...", votingCardSetId);

		try {

			validateUUID(votingCardSetId);
			validateUUID(electionEventId);

			final Status fromStatus = Status.PRECOMPUTED;
			final Status toStatus = Status.COMPUTING;
			checkVotingCardSetStatusTransition(electionEventId, votingCardSetId, fromStatus, toStatus);

			final String verificationCardSetId = votingCardSetRepository.getVerificationCardSetId(votingCardSetId);

			final int chunkCount = setupComponentVerificationDataPayloadFileSystemRepository.getCount(electionEventId, verificationCardSetId);
			for (int i = 0; i < chunkCount; i++) {
				// Retrieve the payload.
				final SetupComponentVerificationDataPayload payload = setupComponentVerificationDataPayloadFileSystemRepository.retrieve(electionEventId,
						verificationCardSetId, i);

				// Validate the signature.

				final boolean isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, payload,
						ChannelSecurityContextData.setupComponentVerificationData(electionEventId, verificationCardSetId),
						payload.getSignature().signatureContents());

				if (isSignatureValid) {
					// The signature is valid, send chunk for processing.
					votingCardSetChoiceCodesService.sendToCompute(payload);
					LOGGER.info("Chunk {}/{} from voting card set {} was sent", i + 1, chunkCount, votingCardSetId);
				} else {
					// The signature is not valid: do not send.
					final String cause = String.format("Chunk %s/%s from voting card set %s was NOT sent: signature is not valid", i + 1, chunkCount,
							votingCardSetId);
					throw new SignatureException(cause);
				}
			}

			// All chunks have been sent, update status.
			configurationEntityStatusService.update(toStatus.name(), votingCardSetId, votingCardSetRepository);
			LOGGER.info("Computation of voting card set {} started", votingCardSetId);

		} finally {
			idleStatusService.freeIdLock(votingCardSetId);
		}
	}
}
