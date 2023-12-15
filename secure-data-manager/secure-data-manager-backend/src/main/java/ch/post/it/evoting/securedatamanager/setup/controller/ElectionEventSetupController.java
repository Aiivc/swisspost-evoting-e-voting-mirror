/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.setup.service.ElectionEventConfigService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The election event end-point.
 */
@RestController
@RequestMapping("/sdm-backend/electionevents")
@Tag(name = "Election event REST API")
@ConditionalOnProperty("role.isSetup")
public class ElectionEventSetupController {

	private final ElectionEventConfigService electionEventConfigService;

	public ElectionEventSetupController(
			final ElectionEventConfigService electionEventConfigService) {
		this.electionEventConfigService = electionEventConfigService;
	}

	/**
	 * Runs the securization of an election event.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param seed            the encryption parameters seed. Must be non-null and a valid seed.
	 */
	@PostMapping(value = "/{electionEventId}", produces = "application/json")
	@Operation(summary = "Secure election event", description = "Service to secure an election event.")
	@ApiResponses(value = { @ApiResponse(responseCode = "404", description = "Not Found") })
	public ResponseEntity<String> secureElectionEvent(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId,
			@Parameter(ref = "seed", required = true)
			@RequestBody
			final String seed) {

		validateUUID(electionEventId);
		validateSeed(seed);

		final boolean result = electionEventConfigService.create(electionEventId, seed);
		if (result) {
			return new ResponseEntity<>(HttpStatus.CREATED);
		}

		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

}
