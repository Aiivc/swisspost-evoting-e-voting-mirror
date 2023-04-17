/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.common.Constants;

@RestController
@RequestMapping("api/v1/processor/configuration/verification-cards/")
public class VerificationCardsController {

	private static final Pattern PARTIAL_UUID_PATTERN;
	private static final String PARTIAL_UUID_REGEX = String.format("^[%s]%s$", "0123456789abcdefABCDEF", "{3,32}");

	static {
		PARTIAL_UUID_PATTERN = Pattern.compile(PARTIAL_UUID_REGEX);
	}

	private final VerificationCardService verificationCardService;

	public VerificationCardsController(final VerificationCardService verificationCardService) {
		this.verificationCardService = verificationCardService;
	}

	/**
	 * @param partialVerificationCardId partial verification card id. Must be non-null and a valid partial UUID.
	 * @return a list of VotingCardDto corresponding to the partial verification id searched.
	 */
	@GetMapping("{partialVerificationCardId}")
	@ResponseStatus(HttpStatus.OK)
	public List<VotingCardDto> searchVerificationCards(
			@PathVariable(Constants.PARTIAL_VERIFICATION_CARD_ID)
			final String partialVerificationCardId) throws TooManyVerificationCardsException {

		validatePartialUUID(partialVerificationCardId);

		return verificationCardService.searchVerificationCards(partialVerificationCardId);
	}

	/**
	 * Block the specified verification card.
	 *
	 * @param votingCardId the voting card id. Must be non-null and a valid UUID.
	 * @return the blocked VotingCardDto.
	 */
	@PutMapping("{votingCardId}")
	@ResponseStatus(HttpStatus.OK)
	public VotingCardDto blockVerificationCard(
			@PathVariable(Constants.VOTING_CARD_ID)
			final String votingCardId) throws VerificationCardNotFoundException {

		validateUUID(votingCardId);

		return verificationCardService.blockVerificationCard(votingCardId);
	}

	private static void validatePartialUUID(final String toValidate) {
		checkNotNull(toValidate);
		if (!VerificationCardsController.PARTIAL_UUID_PATTERN.matcher(toValidate).matches()) {
			throw new FailedValidationException(
					String.format("The given string does not comply with the required format. [string: %s, format: %s].", toValidate,
							VerificationCardsController.PARTIAL_UUID_PATTERN.pattern()));
		}
	}

	/**
	 * Lists all used voting cards for a given election event id.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return The list of used voting cards for a given election event id.
	 */
	@GetMapping(value = "used-voting-cards/{electionEventId}", produces = "application/json")
	@ResponseStatus(HttpStatus.OK)
	public List<UsedVotingCardDTO> getUsedVotingCardsByElectionEventId(
			@PathVariable(Constants.PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId) throws TooManyVerificationCardsException {

		validateUUID(electionEventId);

		return verificationCardService.getUsedVotingCardsByElectionEventId(electionEventId);
	}

}
