/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.online.service.BallotUploadService;
import ch.post.it.evoting.securedatamanager.online.service.ElectoralBoardsUploadService;
import ch.post.it.evoting.securedatamanager.online.service.VotingCardSetUploadService;
import ch.post.it.evoting.securedatamanager.shared.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.service.ElectionEventContextPayloadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The configuration upload end-point.
 */
@RestController
@RequestMapping("/sdm-backend/configurations")
@Tag(name = "Configurations REST API")
public class ConfigurationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigurationController.class);

	private final BallotBoxService ballotBoxService;
	private final BallotUploadService ballotUploadService;
	private final VotingCardSetUploadService votingCardSetUploadService;
	private final ElectoralBoardsUploadService electoralBoardsUploadService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final boolean isVotingPortalEnabled;

	public ConfigurationController(
			final BallotUploadService ballotUploadService,
			final BallotBoxService ballotBoxService,
			final VotingCardSetUploadService votingCardSetUploadService,
			final ElectoralBoardsUploadService electoralBoardsUploadService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {
		this.ballotBoxService = ballotBoxService;
		this.ballotUploadService = ballotUploadService;
		this.votingCardSetUploadService = votingCardSetUploadService;
		this.electoralBoardsUploadService = electoralBoardsUploadService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Uploads data specific to one election event
	 */
	@PostMapping(value = "/electionevent/{electionEventId}", produces = "application/json")
	@ResponseStatus(value = HttpStatus.OK)
	@Operation(summary = "Election event upload configuration", description = "Service to upload the configuration for a given election event.")
	public void uploadElectionEventConfigurationConfiguration(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final
			String electionEventId) {
		validateUUID(electionEventId);

		if (isVotingPortalEnabled) {
			uploadElectionConfiguration(electionEventId);
		} else {
			LOGGER.warn("The application is configured to not have connectivity to Voter Portal, check if this is the expected behavior");
		}
	}

	private void uploadElectionConfiguration(final String electionEventId) {
		checkState(electionEventContextPayloadService.exist(electionEventId), "Election event context does not exist yet. [electionEventId: {}]");

		LOGGER.debug("Uploading the election configuration. [electionEventId: {}]", electionEventId);
		LOGGER.debug("Uploading ballots");
		ballotUploadService.uploadSynchronizableBallots(electionEventId);
		LOGGER.debug("Uploading ballot boxes");
		ballotBoxService.updateSynchronizationStatuses(electionEventId);
		LOGGER.debug("Uploading voting card sets");
		votingCardSetUploadService.uploadSynchronizableVotingCardSets(electionEventId);
		LOGGER.debug("Uploading electoral board");
		electoralBoardsUploadService.uploadSynchronizableElectoralBoards(electionEventId);
	}

}
