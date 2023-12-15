/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.setup.service.SetupComponentEvotingPrintService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/sdm-backend/operation")
@Tag(name = "SDM Operations REST API for Config phase")
@ConditionalOnProperty("role.isSetup")
public class OperationsConfigController {

	private final SetupComponentEvotingPrintService setupComponentEvotingPrintService;

	public OperationsConfigController(final SetupComponentEvotingPrintService setupComponentEvotingPrintService) {
		this.setupComponentEvotingPrintService = setupComponentEvotingPrintService;
	}

	/**
	 * Generates the print file.
	 *
	 * @param electionEventId the election event id.
	 */
	@PostMapping(value = "/electionevent/{electionEventId}/print-files/generate")
	@Operation(summary = "Generate print files", description = "Service to generate the print files.")
	public ResponseEntity<Void> generatePrintFiles(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId) {

		validateUUID(electionEventId);

		setupComponentEvotingPrintService.generate(electionEventId);
		return new ResponseEntity<>(HttpStatus.OK);
	}

}
