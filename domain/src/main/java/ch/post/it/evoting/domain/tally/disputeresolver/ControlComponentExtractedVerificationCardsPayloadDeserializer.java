/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.CONTROL_COMPONENT_EXTRACTED_VERIFICATION_CARDS_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCard;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentExtractedVerificationCardsPayloadDeserializer
		extends ValueDeserializer<ControlComponentExtractedVerificationCardsPayload> {

	@Override
	public ControlComponentExtractedVerificationCardsPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {

		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_EXTRACTED_VERIFICATION_CARDS_PAYLOAD_SCHEMA);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(deserializationContext, encryptionGroupNode);

		final String electionEventId = node.get("electionEventId").asString();

		final int nodeId = node.get("nodeId").asInt();

		final ImmutableList<ExtractedVerificationCard> extractedVerificationCards = ImmutableList.of(deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("extractedVerificationCards"), ExtractedVerificationCard[].class));

		final CryptoPrimitivesSignature signature = deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ControlComponentExtractedVerificationCardsPayload(encryptionGroup, electionEventId, nodeId, extractedVerificationCards,
				signature);
	}
}
