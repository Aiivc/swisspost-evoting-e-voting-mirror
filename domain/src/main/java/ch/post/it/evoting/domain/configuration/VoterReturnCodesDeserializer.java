/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

public class VoterReturnCodesDeserializer extends ValueDeserializer<VoterReturnCodes> {

	/**
	 * The {@code context} must provide the {@link GqGroup} that will be used to reconstruct the underlying {@link PrimeGqElement}s.
	 */
	@Override
	public VoterReturnCodes deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = parser.readValueAsTree();

		final String verificationCardId = node.get("verificationCardId").asString();
		final String voteCastReturnCode = node.get("voteCastReturnCode").asString();

		final GqGroup encryptionGroup = (GqGroup) context.getAttribute("group");
		final GroupVector<ChoiceReturnCodeToEncodedVotingOptionEntry, GqGroup> choiceReturnCodesToEncodedVotingOptions = GroupVector.from(
				ImmutableList.of(context
						.setAttribute("group", encryptionGroup)
						.readTreeAsValue(node.get("choiceReturnCodesToEncodedVotingOptions"), ChoiceReturnCodeToEncodedVotingOptionEntry[].class)
				));

		final ImmutableList<AbstentionChoiceReturnCodeToPresentationGroup> abstentionChoiceReturnCodeToPresentationGroup = ImmutableList.of(context
				.readTreeAsValue(node.get("abstentionChoiceReturnCodeToPresentationGroups"), AbstentionChoiceReturnCodeToPresentationGroup[].class));

		return new VoterReturnCodes(verificationCardId, voteCastReturnCode, choiceReturnCodesToEncodedVotingOptions,
				abstentionChoiceReturnCodeToPresentationGroup);
	}
}
