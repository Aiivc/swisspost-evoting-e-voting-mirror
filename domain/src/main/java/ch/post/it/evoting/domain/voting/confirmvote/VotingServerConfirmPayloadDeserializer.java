/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class VotingServerConfirmPayloadDeserializer extends ValueDeserializer<VotingServerConfirmPayload> {

	@Override
	public VotingServerConfirmPayload deserialize(final JsonParser jsonParser, final DeserializationContext deserializationContext) {
		final JsonNode node = jsonParser.readValueAsTree();
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(deserializationContext, encryptionGroupNode);

		final ConfirmationKey payload = deserializationContext.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("confirmationKey"), ConfirmationKey.class);

		final int confirmationAttemptId = node.get("confirmationAttemptId").asInt();

		final CryptoPrimitivesSignature signature = deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new VotingServerConfirmPayload(encryptionGroup, payload, confirmationAttemptId, signature);
	}
}
