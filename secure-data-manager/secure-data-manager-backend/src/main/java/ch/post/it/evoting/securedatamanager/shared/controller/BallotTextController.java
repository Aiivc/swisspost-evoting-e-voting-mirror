/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.HashMap;
import java.util.Map;

import jakarta.json.JsonObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.repository.BallotTextRepository;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Endpoint for managing ballot texts
 */
@RestController
@RequestMapping("/sdm-backend/ballottexts")
@Tag(name = "Ballot text REST API")
public class BallotTextController {

	@Autowired
	private BallotTextRepository ballotTextRepository;

	/**
	 * Returns an ballot text identified by its id.
	 *
	 * @param electionEventId the election event id.
	 * @param ballotId        ballot id.
	 * @return An election event identified by its id.
	 */
	@GetMapping(value = "/electionevent/{electionEventId}/ballottext/{ballotId}", produces = "application/json")
	@ResponseBody
	@Operation(summary = "List of ballots texts", description = "Service to retrieve the list of ballots texts.")
	@ApiResponses(value = { @ApiResponse(responseCode = "404", description = "Not Found") })
	public ResponseEntity<String> getBallotTexts(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final
			String electionEventId,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final
			String ballotId) {

		validateUUID(electionEventId);
		validateUUID(ballotId);

		final Map<String, Object> params = new HashMap<>();
		params.put("ballot.id", ballotId);
		final String result = ballotTextRepository.list(params);
		final JsonObject jsonObject = JsonUtils.getJsonObject(result);
		if (!jsonObject.isEmpty()) {
			return new ResponseEntity<>(result, HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

}
