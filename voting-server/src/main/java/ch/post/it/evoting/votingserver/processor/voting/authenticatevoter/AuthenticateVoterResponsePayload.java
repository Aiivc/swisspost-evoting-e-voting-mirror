/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.authenticatevoter;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.votingserver.processor.VerificationCardState;
import ch.post.it.evoting.votingserver.processor.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.processor.voting.VoterAuthenticationData;

/**
 * Response to the voting-client after a successful authentication.
 *
 * @param verificationCardState   the current state of the verification card.
 * @param voterAuthenticationData the voter authentication data associated to this verification card.
 * @param verificationCard        the verification card as a json string.
 * @param votingClientPublicKeys  the voting client public keys corresponding to this verification card.
 * @param voterMaterial           the material associated to this verification card.
 */
record AuthenticateVoterResponsePayload(VerificationCardState verificationCardState,
										VoterAuthenticationData voterAuthenticationData,
										String verificationCard,
										VotingClientPublicKeys votingClientPublicKeys,
										VoterMaterial voterMaterial) {

	/**
	 * @throws NullPointerException if any field is null.
	 */
	AuthenticateVoterResponsePayload {
		checkNotNull(verificationCardState);
		checkNotNull(voterAuthenticationData);
		checkNotNull(verificationCard);
		checkNotNull(votingClientPublicKeys);
		checkNotNull(voterMaterial);
	}

}
