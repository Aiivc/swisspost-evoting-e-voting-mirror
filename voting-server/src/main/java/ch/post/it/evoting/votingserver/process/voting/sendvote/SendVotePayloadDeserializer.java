/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;
import static ch.post.it.evoting.votingserver.process.voting.JsonSchemaConstants.SEND_VOTE_PAYLOAD_SCHEMA;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.votingserver.process.voting.AuthenticationChallenge;

public class SendVotePayloadDeserializer extends ValueDeserializer<SendVotePayload> {

	@Override
	public SendVotePayload deserialize(final JsonParser jsonParser, final DeserializationContext deserializationContext) {

		final JsonNode node = validate(jsonParser.readValueAsTree(), SEND_VOTE_PAYLOAD_SCHEMA);

		final ContextIds contextIds = deserializationContext.readTreeAsValue(node.get("contextIds"), ContextIds.class);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(deserializationContext, encryptionGroupNode);

		final EncryptedVerifiableVote encryptedVerifiableVote = deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("encryptedVerifiableVote"), EncryptedVerifiableVote.class);

		final EncryptedAbstentionVector encryptedAbstentionVector = deserializationContext.readTreeAsValue(node.get("encryptedAbstentionVector"),
				EncryptedAbstentionVector.class);

		final AuthenticationChallenge authenticationChallenge = deserializationContext.readTreeAsValue(node.get("authenticationChallenge"),
				AuthenticationChallenge.class);

		return new SendVotePayload(contextIds, encryptionGroup, encryptedVerifiableVote, encryptedAbstentionVector, authenticationChallenge);
	}

}
