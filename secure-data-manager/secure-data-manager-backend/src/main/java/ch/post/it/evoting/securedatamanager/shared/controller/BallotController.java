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

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.repository.BallotRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Endpoint for managing ballot information.
 */
@RestController
@RequestMapping("/sdm-backend/ballots")
@Tag(name = "Ballot REST API")
public class BallotController {

	private final BallotRepository ballotRepository;

	public BallotController(final BallotRepository ballotRepository) {
		this.ballotRepository = ballotRepository;
	}

	/**
	 * Returns a list of ballots identified by an election event identifier.
	 *
	 * @param electionEventId the election event id. Must be non-null and valid UUID.
	 * @return list of ballots identified by an election event identifier.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	@GetMapping(value = "/electionevent/{electionEventId}", produces = "application/json")
	@ResponseBody
	@Operation(summary = "List of ballots", description = "Service to retrieve the list of ballots.")
	public String getBallots(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final
			String electionEventId) {

		validateUUID(electionEventId);

		return ballotRepository.listByElectionEvent(electionEventId);
	}
}
