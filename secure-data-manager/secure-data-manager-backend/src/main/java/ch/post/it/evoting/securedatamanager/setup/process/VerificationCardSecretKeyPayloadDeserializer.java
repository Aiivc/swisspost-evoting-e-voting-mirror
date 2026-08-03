/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;

public class VerificationCardSecretKeyPayloadDeserializer extends ValueDeserializer<VerificationCardSecretKeyPayload> {

	@Override
	public VerificationCardSecretKeyPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {

		final JsonNode node = parser.readValueAsTree();
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(deserializationContext, encryptionGroupNode);
		final String electionEventId = node.get("electionEventId").asString();
		final String verificationCardSetId = node.get("verificationCardSetId").asString();

		final ImmutableList<VerificationCardSecretKey> verificationCardSecretKeys = ImmutableList.of(deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("verificationCardSecretKeys"), VerificationCardSecretKey[].class));

		return new VerificationCardSecretKeyPayload(encryptionGroup, electionEventId, verificationCardSetId, verificationCardSecretKeys);
	}
}
