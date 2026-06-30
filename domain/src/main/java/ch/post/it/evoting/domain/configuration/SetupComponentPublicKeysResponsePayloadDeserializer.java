/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class SetupComponentPublicKeysResponsePayloadDeserializer extends ValueDeserializer<SetupComponentPublicKeysResponsePayload> {
	@Override
	public SetupComponentPublicKeysResponsePayload deserialize(final JsonParser jsonParser, final DeserializationContext deserializationContext) {
		final JsonNode node = jsonParser.readValueAsTree();
		final int nodeId = node.get("nodeId").asInt();
		final String electionEventId = node.get("electionEventId").asString();

		return new SetupComponentPublicKeysResponsePayload(nodeId, electionEventId);
	}
}
