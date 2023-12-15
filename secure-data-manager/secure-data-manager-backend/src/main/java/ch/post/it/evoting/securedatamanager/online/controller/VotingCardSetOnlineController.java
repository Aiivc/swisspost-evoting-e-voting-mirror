/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.online.service.EncryptedLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.online.service.VotingCardSetComputationService;
import ch.post.it.evoting.securedatamanager.online.service.VotingCardSetDownloadService;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.service.ControlComponentPublicKeysService;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;

/**
 * The voting card set end-point for the online SDM.
 */
@RestController
@RequestMapping("sdm-backend/online/votingcardsets/electionevent/{electionEventId}")
public class VotingCardSetOnlineController {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetOnlineController.class);

	private static final String KEYS_NOT_EXIST = "KEYS_NOT_EXIST";
	private static final String KEYS_NOT_EXIST_DESCRIPTION = "The Control Components keys do not exist for this election event.";

	private final IdleStatusService idleStatusService;
	private final VotingCardSetDownloadService votingCardSetDownloadService;
	private final VotingCardSetComputationService votingCardSetComputationService;
	private final ControlComponentPublicKeysService controlComponentPublicKeysService;
	private final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService;

	public VotingCardSetOnlineController(
			final IdleStatusService idleStatusService,
			final VotingCardSetDownloadService votingCardSetDownloadService,
			final VotingCardSetComputationService votingCardSetComputationService,
			final ControlComponentPublicKeysService controlComponentPublicKeysService,
			final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService) {
		this.idleStatusService = idleStatusService;
		this.votingCardSetDownloadService = votingCardSetDownloadService;
		this.votingCardSetComputationService = votingCardSetComputationService;
		this.controlComponentPublicKeysService = controlComponentPublicKeysService;
		this.encryptedLongReturnCodeSharesService = encryptedLongReturnCodeSharesService;
	}

	/**
	 * Sends the voting card set to the voting-server for computation and updates their status to {@link Status#COMPUTING}.
	 * <p>
	 * The requestCCKeys operation must have been done before being able to call the compute endpoint.
	 *
	 * @param electionEventId the election event id.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	@PutMapping("compute")
	public ResponseEntity<String> computeVotingCardSets(
			@PathVariable
			final String electionEventId) {

		validateUUID(electionEventId);

		LOGGER.info("Received request to compute the voting card sets. [electionEventId: {}]", electionEventId);

		// Check if Control Components keys exists.
		if (!controlComponentPublicKeysService.exist(electionEventId)) {
			final ObjectNode errorJson = prepareJsonError(electionEventId, KEYS_NOT_EXIST, KEYS_NOT_EXIST_DESCRIPTION);
			return new ResponseEntity<>(errorJson.toString(), HttpStatus.BAD_REQUEST);
		}

		final String lockId = electionEventId + "-compute";
		if (!idleStatusService.getIdLock(lockId)) {
			LOGGER.info("The voting card sets computation is already processing, doing nothing. [electionEventId: {}]", electionEventId);
			return new ResponseEntity<>(HttpStatus.ACCEPTED);
		}

		try {
			votingCardSetComputationService.computeVotingCardSets(electionEventId);
		} finally {
			idleStatusService.freeIdLock(lockId);
		}

		LOGGER.info("Successfully started computation of voting card sets. [electionEventId: {}]", electionEventId);
		return new ResponseEntity<>(HttpStatus.ACCEPTED);
	}

	/**
	 * Checks if the voting card sets are computed.
	 *
	 * @param electionEventId the election event id.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	@PostMapping("status")
	public void checkVotingCardSetsComputeStatus(
			@PathVariable
			final String electionEventId) {

		validateUUID(electionEventId);

		LOGGER.info("Received request to check the voting card sets computing status. [electionEventId: {}]", electionEventId);

		encryptedLongReturnCodeSharesService.updateVotingCardSetsComputationStatus(electionEventId);
	}

	/**
	 * Downloads the computed voting card set and updates its status to {@link Status#VCS_DOWNLOADED}.
	 *
	 * @param electionEventId the election event id.
	 * @param votingCardSetId the voting card set id.
	 * @throws FailedValidationException if {@code electionEventId} or {@code votingCardSetId} is not a valid UUID.
	 */
	@PutMapping("votingcardset/{votingCardSetId}/download")
	public ResponseEntity<Object> downloadVotingCardSets(
			@PathVariable
			final String electionEventId,
			@PathVariable
			final String votingCardSetId) throws IOException, ResourceNotFoundException {

		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		LOGGER.info("Received request to download the voting card set. [electionEventId: {}, votingCardSetId: {}]", electionEventId, votingCardSetId);

		ResponseEntity<Object> response;
		try {
			votingCardSetDownloadService.download(votingCardSetId, electionEventId);
			response = new ResponseEntity<>(HttpStatus.NO_CONTENT);
		} catch (final InvalidStatusTransitionException e) {
			LOGGER.info("Error trying to set voting card set status to downloaded. [electionEventId: {}, votingCardSetId: {}]", electionEventId,
					votingCardSetId, e);
			response = ResponseEntity.badRequest().build();
		}
		return response;
	}

	private ObjectNode prepareJsonError(final String electionEventId, final String code, final String description) {
		final ObjectNode rootNode = JsonNodeFactory.instance.objectNode();
		final ObjectNode errorNode = rootNode.putObject("error");
		errorNode.put("code", code);
		errorNode.put("description", description);
		final ObjectNode context = errorNode.putObject("context");
		context.put("electionEventId", electionEventId);

		return rootNode;
	}

}
