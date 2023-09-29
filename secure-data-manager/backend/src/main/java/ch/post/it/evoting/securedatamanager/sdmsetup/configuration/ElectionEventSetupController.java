/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.io.IOException;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.securedatamanager.sdmcommon.CCKeysNotExistException;
import ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting.ElectionEventConfigService;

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

	private static final String KEYS_NOT_EXIST = "KEYS_NOT_EXIST";
	private static final String KEYS_NOT_EXIST_DESCRIPTION = "The Control Components keys do not exist for this election event.";

	private final ElectionEventConfigService electionEventConfigService;

	public ElectionEventSetupController(
			final ElectionEventConfigService electionEventConfigService) {
		this.electionEventConfigService = electionEventConfigService;
	}

	/**
	 * Runs the securization of an election event.
	 *
	 * @param electionEventId the election event id.
	 * @return a list of ids of the created election events.
	 */
	@PostMapping(value = "/{electionEventId}", produces = "application/json")
	@Operation(summary = "Secure election event", description = "Service to secure an election event.")
	@ApiResponses(value = { @ApiResponse(responseCode = "404", description = "Not Found") })
	public ResponseEntity<String> secureElectionEvent(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final
			String electionEventId) throws IOException {

		validateUUID(electionEventId);

		final boolean result;
		try {
			result = electionEventConfigService.create(electionEventId);
		} catch (final CCKeysNotExistException e) {
			final ObjectNode errorJson = prepareJsonError(electionEventId, KEYS_NOT_EXIST, KEYS_NOT_EXIST_DESCRIPTION);
			return new ResponseEntity<>(errorJson.toString(), HttpStatus.BAD_REQUEST);
		}

		if (result) {
			return new ResponseEntity<>(HttpStatus.CREATED);
		}

		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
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
