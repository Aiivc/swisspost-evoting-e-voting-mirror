/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.confirmvote;

import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;
import static ch.post.it.evoting.votingserver.process.voting.JsonSchemaConstants.CONFIRM_VOTE_PAYLOAD_SCHEMA;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.votingserver.process.voting.AuthenticationChallenge;

public class ConfirmVotePayloadDeserializer extends ValueDeserializer<ConfirmVotePayload> {

	@Override
	public ConfirmVotePayload deserialize(final JsonParser jsonParser, final DeserializationContext deserializationContext) {

		final JsonNode node = validate(jsonParser.readValueAsTree(), CONFIRM_VOTE_PAYLOAD_SCHEMA);

		final ContextIds contextIds = deserializationContext.readTreeAsValue(node.get("contextIds"), ContextIds.class);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(deserializationContext, encryptionGroupNode);

		final GqElement confirmationKey = deserializationContext
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("confirmationKey"), GqElement.class);

		final AuthenticationChallenge authenticationChallenge = deserializationContext.readTreeAsValue(node.get("authenticationChallenge"),
				AuthenticationChallenge.class);

		return new ConfirmVotePayload(contextIds, encryptionGroup, confirmationKey, authenticationChallenge);
	}

}
