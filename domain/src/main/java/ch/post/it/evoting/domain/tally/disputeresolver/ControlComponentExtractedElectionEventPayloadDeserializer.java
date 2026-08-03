/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.CONTROL_COMPONENT_EXTRACTED_ELECTION_EVENT_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ControlComponentExtractedElectionEventPayloadDeserializer extends ValueDeserializer<ControlComponentExtractedElectionEventPayload> {

	@Override
	public ControlComponentExtractedElectionEventPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext) {

		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_EXTRACTED_ELECTION_EVENT_PAYLOAD_SCHEMA);

		final int nodeId = node.get("nodeId").asInt();
		final ExtractedElectionEvent extractedElectionEvent = deserializationContext.readTreeAsValue(node.get("extractedElectionEvent"),
				ExtractedElectionEvent.class);
		final CryptoPrimitivesSignature signature = deserializationContext.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ControlComponentExtractedElectionEventPayload(nodeId, extractedElectionEvent, signature);
	}
}
