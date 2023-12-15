/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.setup.service.ElectoralBoardConfigService;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The REST endpoint for accessing electoral board data in Configuration phase.
 */
@RestController
@RequestMapping("/sdm-backend/electoralboard-management")
@Tag(name = "Electoral board REST API")
@ConditionalOnProperty("role.isSetup")
public class ElectoralBoardConfigController {
	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardConfigController.class);
	private final ElectoralBoardConfigService electoralBoardConfigService;

	public ElectoralBoardConfigController(final ElectoralBoardConfigService electoralBoardConfigService) {
		this.electoralBoardConfigService = electoralBoardConfigService;
	}

	/**
	 * Execute the constitute action: compute EB keypair from the EB passwords and persist the hashes of the EB passwords.
	 *
	 * @param electionEventId         the election event id.
	 * @param electoralBoardId        the electoral board id.
	 * @param electoralBoardPasswords the list of members' password.
	 */
	@PostMapping(value = "electionevents/{electionEventId}/electoralboards/{electoralBoardId}")
	@Operation(summary = "Constitute Service", description = "Service to compute a key pair and save hashes of passwords.")
	public ResponseEntity<Void> constitute(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electoralBoardId,
			@Parameter(ref = "electoralBoardPasswords", required = true)
			@RequestBody
			final List<char[]> electoralBoardPasswords) {

		validateUUID(electionEventId);
		validateUUID(electoralBoardId);
		checkNotNull(electoralBoardPasswords);
		checkArgument(electoralBoardPasswords.size() >= 2);

		LOGGER.info("Received request to constitute electoral board. [electionEventId: {}, electoralBoardId: {}]", electionEventId, electoralBoardId);

		if (electoralBoardConfigService.constitute(electionEventId, electoralBoardId, electoralBoardPasswords)) {
			return new ResponseEntity<>(HttpStatus.OK);
		}

		return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);
	}

	/**
	 * Change the state of the electoral board from constituted to signed for a given election event and electoral board id.
	 *
	 * @param electionEventId  the election event id.
	 * @param electoralBoardId the electoral board id.
	 * @return HTTP status code 200 - If the electoral board is successfully signed. HTTP status code 404 - If the resource is not found. HTTP status
	 * code 412 - If the electoral board is already signed.
	 */
	@PutMapping(value = "electionevents/{electionEventId}/electoralboards/{electoralBoardId}")
	@Operation(summary = "Sign electoral board", description = "Service to change the state of the electoral board from constituted to signed for a given election event and electoral board id..")
	@ApiResponses(value = { @ApiResponse(responseCode = "404", description = "Not Found"), @ApiResponse(responseCode = "412", description = "Precondition Failed") })
	public ResponseEntity<Void> signElectoralBoard(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electoralBoardId) {

		validateUUID(electionEventId);
		validateUUID(electoralBoardId);

		try {
			if (electoralBoardConfigService.sign(electionEventId, electoralBoardId)) {
				return new ResponseEntity<>(HttpStatus.OK);
			} else {
				LOGGER.error("An error occurred while fetching the given electoral board to sign");
				return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);
			}
		} catch (final ResourceNotFoundException e) {
			LOGGER.error("An error occurred while fetching the given electoral board to sign", e);
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}
}
