/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.repository.ElectoralBoardRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The REST endpoint for accessing electoral board data.
 */
@RestController
@RequestMapping("/sdm-backend/electoralboard-management")
@Tag(name = "Electoral board REST API")
public class ElectoralBoardController {
	private final ElectoralBoardRepository electoralBoardRepository;

	public ElectoralBoardController(final ElectoralBoardRepository electoralBoardRepository) {
		this.electoralBoardRepository = electoralBoardRepository;
	}

	/**
	 * Returns a list of electoral boards identified by an election event identifier.
	 *
	 * @param electionEventId the election event id.
	 * @return a list of electoral boards belong to an election event.
	 */
	@GetMapping(value = "electionevents/{electionEventId}/electoralboards", produces = "application/json")
	@ResponseBody
	@Operation(summary = "List electoral boards", description = "Service to retrieve the list of electoral boards for a given election event.")
	public String getElectoralBoards(
			@PathVariable
			final String electionEventId) {

		validateUUID(electionEventId);

		return electoralBoardRepository.listByElectionEvent(electionEventId);
	}
}
