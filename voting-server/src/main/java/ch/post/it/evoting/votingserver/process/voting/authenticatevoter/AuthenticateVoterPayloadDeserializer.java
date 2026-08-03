/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.authenticatevoter;

import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;
import static ch.post.it.evoting.votingserver.process.voting.JsonSchemaConstants.AUTHENTICATE_VOTER_PAYLOAD_SCHEMA;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import ch.post.it.evoting.votingserver.process.voting.AuthenticationChallenge;

public class AuthenticateVoterPayloadDeserializer extends ValueDeserializer<AuthenticateVoterPayload> {

	@Override
	public AuthenticateVoterPayload deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = validate(parser.readValueAsTree(), AUTHENTICATE_VOTER_PAYLOAD_SCHEMA);

		final String electionEventId = node.get("electionEventId").asString();
		final AuthenticationChallenge authenticationChallenge = context.readTreeAsValue(node.get("authenticationChallenge"),
				AuthenticationChallenge.class);

		return new AuthenticateVoterPayload(electionEventId, authenticationChallenge);
	}
}
