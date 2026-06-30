/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;

import tools.jackson.core.JsonParser;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class VoterReturnCodesPayloadDeserializer extends ValueDeserializer<VoterReturnCodesPayload> {

	@Override
	public VoterReturnCodesPayload deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = parser.readValueAsTree();

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(context, encryptionGroupNode);

		final String electionEventId = node.get("electionEventId").asString();
		final String verificationCardSetId = node.get("verificationCardSetId").asString();

		final ImmutableList<VoterReturnCodes> voterReturnCodes = ImmutableList.from(context.setAttribute("group", encryptionGroup)
				.readValue(node.get("voterReturnCodes").traverse(parser.objectReadContext()), new TypeReference<>() {}));

		return new VoterReturnCodesPayload(encryptionGroup, electionEventId, verificationCardSetId, voterReturnCodes);
	}
}
