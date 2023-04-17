/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.votingserver.common.Constants;
import ch.post.it.evoting.votingserver.processor.voting.AuthenticationChallenge;

@RestController
@RequestMapping("api/v1/processor/voting/authenticatevoter")
public class AuthenticationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationController.class);

	private final AuthenticationService authenticationService;

	public AuthenticationController(final AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

	@PostMapping("electionevent/{electionEventId}/credentialId/{credentialId}/authenticate")
	public AuthenticateVoterResponsePayload authenticate(
			@PathVariable(Constants.PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@PathVariable(Constants.PARAMETER_VALUE_CREDENTIAL_ID)
			final String credentialId,
			@RequestBody
			final AuthenticateVoterPayload authenticateVoterPayload) {

		validateUUID(electionEventId);
		validateUUID(credentialId);
		checkArgument(electionEventId.equals(authenticateVoterPayload.electionEventId()));

		final AuthenticationChallenge authenticationChallenge = authenticateVoterPayload.authenticationChallenge();
		final String payloadCredentialId = authenticationChallenge.derivedVoterIdentifier();
		checkArgument(credentialId.equals(payloadCredentialId), "The request credential id does not match the payload credential id.");

		LOGGER.info("Received request to authenticate voter. [electionEventId: {}, credentialId: {}]", electionEventId, credentialId);

		return authenticationService.authenticate(electionEventId, authenticationChallenge);
	}

}
