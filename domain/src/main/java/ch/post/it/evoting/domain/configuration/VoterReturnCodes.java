/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;

public record VoterReturnCodes(String verificationCardId,
							   String voteCastReturnCode,
							   Map<String, Integer> choiceReturnCodesToEncodedVotingOptions) {

	public VoterReturnCodes {
		validateUUID(verificationCardId);
		checkNotNull(voteCastReturnCode);
		checkNotNull(choiceReturnCodesToEncodedVotingOptions);
	}

}

