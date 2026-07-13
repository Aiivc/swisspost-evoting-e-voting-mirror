/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateShortVoteCastReturnCode;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import tools.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

@JsonDeserialize(using = VoterReturnCodesDeserializer.class)
@JsonPropertyOrder({ "verificationCardId", "voteCastReturnCode", "choiceReturnCodesToEncodedVotingOptions",
		"abstentionChoiceReturnCodeToPresentationGroups" })
public record VoterReturnCodes(String verificationCardId,
                               String voteCastReturnCode,
                               GroupVector<ChoiceReturnCodeToEncodedVotingOptionEntry, GqGroup> choiceReturnCodesToEncodedVotingOptions,
                               ImmutableList<AbstentionChoiceReturnCodeToPresentationGroup> abstentionChoiceReturnCodeToPresentationGroups
) {

	public VoterReturnCodes {
		validateUUID(verificationCardId);
		validateShortVoteCastReturnCode(voteCastReturnCode);
		checkNotNull(choiceReturnCodesToEncodedVotingOptions);
		checkNotNull(abstentionChoiceReturnCodeToPresentationGroups);
	}

}

