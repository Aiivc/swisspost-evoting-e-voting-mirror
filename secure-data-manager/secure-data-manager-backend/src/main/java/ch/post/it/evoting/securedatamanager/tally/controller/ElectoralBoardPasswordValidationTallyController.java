/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.tally.service.ElectoralBoardTallyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The REST endpoint for accessing electoral board data in Tally phase.
 */
@RestController
@RequestMapping("/sdm-backend/electoralboardpasswords")
@Tag(name = "Electoral board password validation REST API")
@ConditionalOnProperty("role.isTally")
public class ElectoralBoardPasswordValidationTallyController {
	private final ElectoralBoardTallyService electoralBoardTallyService;

	public ElectoralBoardPasswordValidationTallyController(final ElectoralBoardTallyService electoralBoardTallyService) {
		this.electoralBoardTallyService = electoralBoardTallyService;
	}

	/**
	 * Validates an electoral board member's password against its persisted hash.
	 *
	 * @param electionEventId        the election event id.
	 * @param electoralBoardId       the electoral board id.
	 * @param memberIndex            the index of the member in the member list.
	 * @param electoralBoardPassword the member's password.
	 */
	@PutMapping(value = "electionevents/{electionEventId}/electoralboards/{electoralBoardId}")
	@Operation(summary = "Validate electoral board password", description = "Service to validate the electoral board password against its hash.")
	public ResponseEntity<Void> validatePassword(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electoralBoardId,
			@Parameter(ref = "index", required = true)
			@RequestParam
			final int memberIndex,
			@Parameter(ref = "electoralBoardPassword", required = true)
			@RequestBody
			final char[] electoralBoardPassword) {

		validateUUID(electionEventId);
		validateUUID(electoralBoardId);
		checkNotNull(electoralBoardPassword);

		if (electoralBoardTallyService.verifyElectoralBoardMemberPassword(electionEventId, memberIndex, electoralBoardPassword)) {
			return new ResponseEntity<>(HttpStatus.OK);
		}

		return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);
	}
}
