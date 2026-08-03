/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.CONTROL_COMPONENT_LCC_SHARE_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentlCCSharePayloadDeserializer extends ValueDeserializer<ControlComponentlCCSharePayload> {

	@Override
	public ControlComponentlCCSharePayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {
		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_LCC_SHARE_PAYLOAD_SCHEMA);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(deserializationContext, encryptionGroupNode);

		final LongChoiceReturnCodeShare payload = deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("longChoiceReturnCodeShare"), LongChoiceReturnCodeShare.class);

		final CryptoPrimitivesSignature signature = deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ControlComponentlCCSharePayload(encryptionGroup, payload, signature);
	}
}
