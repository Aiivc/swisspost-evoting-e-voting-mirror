/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.api;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.services.application.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotUploadService;
import ch.post.it.evoting.securedatamanager.services.application.service.ElectoralAuthoritiesUploadService;
import ch.post.it.evoting.securedatamanager.services.application.service.VotingCardSetUploadService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

/**
 * The configuration upload end-point.
 */
@RestController
@RequestMapping("/sdm-backend/configurations")
@Api(value = "Configurations REST API")
public class ConfigurationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigurationController.class);

	private final BallotUploadService ballotUploadService;

	private final BallotBoxService ballotBoxService;
	private final VotingCardSetUploadService votingCardSetUploadService;
	private final ElectoralAuthoritiesUploadService electoralAuthoritiesUploadService;

	@Value("${voting.portal.enabled}")
	private boolean isVoterPortalEnabled;

	public ConfigurationController(
			final BallotUploadService ballotUploadService,
			final BallotBoxService ballotBoxService,
			final VotingCardSetUploadService votingCardSetUploadService,
			final ElectoralAuthoritiesUploadService electoralAuthoritiesUploadService) {
		this.ballotUploadService = ballotUploadService;
		this.ballotBoxService = ballotBoxService;
		this.votingCardSetUploadService = votingCardSetUploadService;
		this.electoralAuthoritiesUploadService = electoralAuthoritiesUploadService;
	}

	/**
	 * Uploads data specific to one election event
	 */
	@PostMapping(value = "/electionevent/{electionEventId}", produces = "application/json")
	@ResponseStatus(value = HttpStatus.OK)
	@ApiOperation(value = "Election event upload configuration", notes = "Service to upload the configuration for a given election event.")
	public void uploadElectionEventConfigurationConfiguration(
			@ApiParam(value = "String", required = true)
			@PathVariable
			final
			String electionEventId) {

		validateUUID(electionEventId);

		if (isVoterPortalEnabled) {
			uploadElectionEventData(electionEventId);
		} else {
			LOGGER.warn("The application is configured to not have connectivity to Voter Portal, check if this is the expected behavior");
		}
	}

	private void uploadElectionEventData(final String electionEventId) {
		LOGGER.info("Uploading the configuration of election event {}", electionEventId);

		LOGGER.info("Uploading ballots");
		ballotUploadService.uploadSynchronizableBallots(electionEventId);
		LOGGER.info("Uploading ballot boxes");
		ballotBoxService.updateSynchronizationStatuses(electionEventId);
		LOGGER.info("Uploading voting card sets");
		votingCardSetUploadService.uploadSynchronizableVotingCardSets(electionEventId);
		LOGGER.info("Uploading electoral authorities");
		electoralAuthoritiesUploadService.uploadSynchronizableElectoralAuthorities(electionEventId);
	}

}
