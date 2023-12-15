/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import ch.post.it.evoting.securedatamanager.setup.service.VotingCardSetGenerateService;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The voting card set end-point.
 */
@RestController
@RequestMapping("/sdm-backend/votingcardsets")
@Tag(name = "Voting card set REST API")
@ConditionalOnProperty("role.isSetup")
public class VotingCardSetGenerationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetGenerationController.class);
	private final VotingCardSetGenerateService votingCardSetGenerateService;

	public VotingCardSetGenerationController(final VotingCardSetGenerateService votingCardSetGenerateService) {
		this.votingCardSetGenerateService = votingCardSetGenerateService;
	}

	/**
	 * Stores a list of voting card sets.
	 *
	 * @param electionEventId the election event id.
	 * @param votingCardSetId the voting card set id.
	 * @return a list of ids of the created voting card sets.
	 * @throws InvalidStatusTransitionException
	 */
	@PostMapping(value = "/electionevent/{electionEventId}/votingcardset/{votingCardSetId}", produces = "application/json")
	@Operation(summary = "Create voting card set", description = "Service to create a voting card set.")
	@ApiResponses(value = { @ApiResponse(responseCode = "404", description = "Not Found") })
	public ResponseEntity<Object> generateVotingCardSet(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String votingCardSetId,
			final UriComponentsBuilder uriBuilder)
			throws ResourceNotFoundException, InvalidStatusTransitionException {

		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		LOGGER.info("Received request to generate the voting cards. [electionEventId: {}, votingCardSetId: {}]", electionEventId, votingCardSetId);

		if (votingCardSetGenerateService.generate(electionEventId, votingCardSetId)) {
			LOGGER.info("Voting cards generation successfully started. [electionEventId: {}, votingCardSetId: {}]", electionEventId, votingCardSetId);
			return ResponseEntity.status(HttpStatus.CREATED).build();
		}

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	}

}
