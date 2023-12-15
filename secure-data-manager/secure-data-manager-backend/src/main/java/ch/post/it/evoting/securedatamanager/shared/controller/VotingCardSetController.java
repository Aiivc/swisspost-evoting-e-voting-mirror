/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.HashMap;
import java.util.Map;

import jakarta.json.JsonObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;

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
public class VotingCardSetController {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetController.class);

	private final VotingCardSetRepository votingCardSetRepository;

	public VotingCardSetController(final VotingCardSetRepository votingCardSetRepository) {
		this.votingCardSetRepository = votingCardSetRepository;
	}

	/**
	 * Returns a voting card set identified by election event and its id.
	 *
	 * @param electionEventId the election event id.
	 * @param votingCardSetId the voting card set id.
	 * @return An voting card set identified by election event and its id.
	 */
	@GetMapping(value = "/electionevent/{electionEventId}/votingcardset/{votingCardSetId}", produces = "application/json")
	@ResponseBody
	@Operation(summary = "Get voting card set", description = "Service to retrieve a given voting card set.")
	@ApiResponses(value = { @ApiResponse(responseCode = "404", description = "Not Found") })
	public ResponseEntity<String> getVotingCardSet(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String votingCardSetId) {

		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		final Map<String, Object> attributeValueMap = new HashMap<>();
		attributeValueMap.put(JsonConstants.ID, votingCardSetId);
		attributeValueMap.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);
		final String result = votingCardSetRepository.find(attributeValueMap);
		final JsonObject jsonObject = JsonUtils.getJsonObject(result);
		if (!jsonObject.isEmpty()) {
			return new ResponseEntity<>(result, HttpStatus.OK);
		}
		LOGGER.info("No voting card set found. [electionEventId: {}, votingCardSetId: {}]", electionEventId, votingCardSetId);
		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

	/**
	 * Returns a list of all voting card sets.
	 *
	 * @param electionEventId the election event id.
	 * @return The list of voting card sets.
	 */
	@GetMapping(value = "/electionevent/{electionEventId}", produces = "application/json")
	@ResponseBody
	@Operation(summary = "List voting card sets", description = "Service to retrieve the list of voting card sets.")
	public String getVotingCardSets(
			@PathVariable
			final String electionEventId) {
		validateUUID(electionEventId);

		final Map<String, Object> attributeValueMap = new HashMap<>();
		attributeValueMap.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);
		return votingCardSetRepository.list(attributeValueMap);
	}
}
