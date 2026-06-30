/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.DISPUTE_RESOLVER_RESOLVED_CONFIRMED_VOTES_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class DisputeResolverResolvedConfirmedVotesPayloadDeserializer
		extends ValueDeserializer<DisputeResolverResolvedConfirmedVotesPayload> {

	@Override
	public DisputeResolverResolvedConfirmedVotesPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {

		final JsonNode root = parser.readValueAsTree();

		final JsonNode node = validate(root, DISPUTE_RESOLVER_RESOLVED_CONFIRMED_VOTES_PAYLOAD_SCHEMA);

		final String electionEventId = node.get("electionEventId").stringValue();

		final ResolvedConfirmedVote[] votesArray =
				deserializationContext.readTreeAsValue(node.get("resolvedConfirmedVotes"), ResolvedConfirmedVote[].class);
		final ImmutableList<ResolvedConfirmedVote> resolvedConfirmedVotes = ImmutableList.of(votesArray);

		final CryptoPrimitivesSignature signature =
				deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new DisputeResolverResolvedConfirmedVotesPayload(electionEventId, resolvedConfirmedVotes, signature);

	}
}
