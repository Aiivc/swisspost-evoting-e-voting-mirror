/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class VotingServerEncryptedVotePayloadDeserializer extends ValueDeserializer<VotingServerEncryptedVotePayload> {

	@Override
	public VotingServerEncryptedVotePayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {

		final JsonNode node = parser.readValueAsTree();
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(deserializationContext, encryptionGroupNode);

		final EncryptedVerifiableVote vote = deserializationContext.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("encryptedVerifiableVote"), EncryptedVerifiableVote.class);

		final CryptoPrimitivesSignature signature = deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new VotingServerEncryptedVotePayload(encryptionGroup, vote, signature);
	}
}
