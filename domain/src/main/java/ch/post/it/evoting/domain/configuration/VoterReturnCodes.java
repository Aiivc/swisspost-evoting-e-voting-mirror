/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import tools.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

@JsonDeserialize(using = VoterReturnCodesDeserializer.class)
@JsonPropertyOrder({"verificationCardId", "voteCastReturnCode", "choiceReturnCodesToEncodedVotingOptions"})
public record VoterReturnCodes(String verificationCardId,
							   String voteCastReturnCode,
							   GroupVector<ChoiceReturnCodeToEncodedVotingOptionEntry, GqGroup> choiceReturnCodesToEncodedVotingOptions
) {

	public VoterReturnCodes {
		validateUUID(verificationCardId);
		checkNotNull(voteCastReturnCode);
		checkNotNull(choiceReturnCodesToEncodedVotingOptions);
	}

}

