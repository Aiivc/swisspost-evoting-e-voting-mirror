/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentPartialDecryptPayloadDeserializer extends ValueDeserializer<ControlComponentPartialDecryptPayload> {

	@Override
	public ControlComponentPartialDecryptPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {

		final JsonNode node = parser.readValueAsTree();
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(deserializationContext, encryptionGroupNode);

		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("partiallyDecryptedEncryptedPCC"), PartiallyDecryptedEncryptedPCC.class);

		final CryptoPrimitivesSignature signature = deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ControlComponentPartialDecryptPayload(encryptionGroup, partiallyDecryptedEncryptedPCC, signature);
	}

}
