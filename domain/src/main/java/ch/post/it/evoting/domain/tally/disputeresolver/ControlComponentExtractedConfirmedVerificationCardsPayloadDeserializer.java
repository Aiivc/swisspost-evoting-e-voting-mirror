/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.domain.voting.JsonSchemaConstants.CONTROL_COMPONENT_EXTRACTED_CONFIRMED_VERIFICATION_CARDS_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentExtractedConfirmedVerificationCardsPayloadDeserializer
		extends JsonDeserializer<ControlComponentExtractedConfirmedVerificationCardsPayload> {

	@Override
	public ControlComponentExtractedConfirmedVerificationCardsPayload deserialize(final JsonParser parser,
			final DeserializationContext deserializationContext)
			throws IOException {

		final ObjectMapper mapper = (ObjectMapper) parser.getCodec();
		final JsonNode node = validate(mapper.readTree(parser), CONTROL_COMPONENT_EXTRACTED_CONFIRMED_VERIFICATION_CARDS_PAYLOAD_SCHEMA);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(mapper, encryptionGroupNode);

		final String electionEventId = node.get("electionEventId").asText();

		final int nodeId = mapper.readValue(node.get("nodeId").toString(), Integer.class);

		final ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards = node.get(
						"extractedConfirmedVerificationCards")
				.properties()
				.stream()
				.collect(toImmutableMap(
						Map.Entry::getKey,
						property -> {
							try {
								return ImmutableList.of(mapper.reader()
										.withAttribute("group", encryptionGroup)
										.readValue(property.getValue().toString(), ExtractedConfirmedVerificationCard[].class));
							} catch (final IOException e) {
								throw new UncheckedIOException(e);
							}
						}));

		final CryptoPrimitivesSignature signature = mapper.reader()
				.readValue(node.get("signature").toString(), CryptoPrimitivesSignature.class);

		return new ControlComponentExtractedConfirmedVerificationCardsPayload(encryptionGroup, electionEventId, nodeId,
				extractedConfirmedVerificationCards, signature);
	}
}
