/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

/**
 * Regroups the input values needed by the VerifyAuthenticationChallenge algorithm.
 */
public record VerifyAuthenticationChallengeInput(String credentialId, String derivedAuthenticationChallenge, String baseAuthenticationChallenge) {

	public VerifyAuthenticationChallengeInput {
		validateUUID(credentialId);
		validateBase64Encoded(derivedAuthenticationChallenge);
		validateBase64Encoded(baseAuthenticationChallenge);
	}
}
