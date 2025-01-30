/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.cardmanagementapi;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validatePartialUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.votingserver.process.Constants.PARAMETER_VALUE_ELECTION_EVENT_ID;
import static ch.post.it.evoting.votingserver.process.Constants.VOTING_CARD_ID;
import static ch.post.it.evoting.votingserver.process.VerificationCardService.MIN_PARTIAL_UUID_LENGTH;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.process.ElectionEventContextService;
import ch.post.it.evoting.votingserver.process.ElectionEventDTO;
import ch.post.it.evoting.votingserver.process.ElectionEventService;
import ch.post.it.evoting.votingserver.process.VerificationCardService;
import ch.post.it.evoting.votingserver.process.VotingCardDto;

@RestController
@RequestMapping("api/v1/votingcardmanager")
public class VotingCardManagerController {

	private final ElectionEventService electionEventService;
	private final ElectionEventContextService electionEventContextService;
	private final VerificationCardService verificationCardService;

	public VotingCardManagerController(
			final ElectionEventService electionEventService,
			final VerificationCardService verificationCardService,
			final ElectionEventContextService electionEventContextService) {
		this.verificationCardService = verificationCardService;
		this.electionEventService = electionEventService;
		this.electionEventContextService = electionEventContextService;
	}

	/**
	 * @param votingCardId voting card id. Must be non-null and a valid UUID.
	 * @return a VotingCardDto corresponding to the id searched.
	 */
	@GetMapping("votingcards/{" + VOTING_CARD_ID + "}")
	@ResponseStatus(HttpStatus.OK)
	public VotingCardDto getVotingCard(
			@PathVariable(VOTING_CARD_ID)
			final String votingCardId) {

		try {
			validateUUID(votingCardId);

		} catch (final NullPointerException | FailedValidationException exception) {
			throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED,
					"The voting card UUID is invalid.");
		}

		return verificationCardService.getVotingCard(votingCardId);
	}

	/**
	 * @param partialVotingCardId partial voting card id. Must be non-null and a valid partial UUID with minimal length of
	 *                            {@value VerificationCardService#MIN_PARTIAL_UUID_LENGTH}.
	 * @return a list of VotingCardDto corresponding to the partial voting id searched.
	 */
	@PostMapping("votingcards/query")
	@ResponseStatus(HttpStatus.OK)
	public ImmutableList<VotingCardDto> searchVotingCards(
			@RequestBody
			final String partialVotingCardId) {

		try {
			validatePartialUUID(partialVotingCardId, MIN_PARTIAL_UUID_LENGTH);

		} catch (final IllegalStateException | NullPointerException | FailedValidationException exception) {
			throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED,
					"The partial UUID is invalid, length < 3 or not contains only hexadecimal characters");
		}

		try {
			return verificationCardService.searchVotingCards(partialVotingCardId);

		} catch (final TooManyVerificationCardsException exception) {
			throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED, exception.getMessage());
		}
	}

	/**
	 * Block the specified voting card.
	 *
	 * @param votingCardId the voting card id. Must be non-null and a valid UUID.
	 * @return the blocked VotingCardDto.
	 */
	@PostMapping("votingcards/{" + VOTING_CARD_ID + "}/block")
	@ResponseStatus(HttpStatus.OK)
	public VotingCardDto blockVotingCard(
			@PathVariable(VOTING_CARD_ID)
			final String votingCardId) {

		try {
			validateUUID(votingCardId);

		} catch (final NullPointerException | FailedValidationException exception) {
			throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED,
					"The voting card UUID is invalid.");
		}

		return verificationCardService.blockVotingCard(votingCardId);
	}

	/**
	 * Lists all used voting cards for a given election event id.
	 *
	 * @param electionEventId   the election event id. Must be non-null and a valid UUID.
	 * @param fromLocalDateTime the date and time from which to list the used voting cards. Optional.
	 * @return The list of used voting cards for a given election event id and, if provided, from a given date and time.
	 */
	@PostMapping(value = "electionevents/{" + PARAMETER_VALUE_ELECTION_EVENT_ID + "}/votingcards/used", produces = "application/json")
	@ResponseStatus(HttpStatus.OK)
	public ImmutableList<UsedVotingCardDTO> getUsedVotingCardsByElectionEventId(
			@PathVariable(PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@RequestBody(required = false)
			final LocalDateTime fromLocalDateTime) {

		try {
			validateUUID(electionEventId);
		} catch (final NullPointerException | FailedValidationException exception) {
			throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED,
					String.format("The election event id is invalid. [electionEventId: %s]", electionEventId));
		}

		if (!electionEventService.exists(electionEventId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					String.format("The election event id does not correspond to any existing event. [electionEventId: %s]", electionEventId));
		}

		return verificationCardService.getUsedVotingCardsByElectionEventIdAndByFromLocalDateTime(electionEventId,
				Optional.ofNullable(fromLocalDateTime));
	}


	/**
	 * Lists all election events.
	 *
	 * @return The list of all election events.
	 */
	@GetMapping(value = "electionevents/overview", produces = "application/json")
	@ResponseStatus(HttpStatus.OK)
	public ImmutableList<ElectionEventDTO> getAllElectionEvents(){
		return electionEventContextService.retrieveAll();
	}
}
