/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.generators.ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A controlComponentExtractedConfirmedVerificationCardsPayload")
class ControlComponentExtractedConfirmedVerificationCardsPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

	private static ControlComponentExtractedConfirmedVerificationCardsPayload controlComponentExtractedConfirmedVerificationCardsPayload;
	private static String electionEventId;
	private static int nodeId;
	private static GqGroup encryptionGroup;
	private static ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		final ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator generator = new ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator();
		controlComponentExtractedConfirmedVerificationCardsPayload = generator.generate().getLast();
		encryptionGroup = controlComponentExtractedConfirmedVerificationCardsPayload.getEncryptionGroup();
		electionEventId = controlComponentExtractedConfirmedVerificationCardsPayload.getElectionEventId();
		nodeId = controlComponentExtractedConfirmedVerificationCardsPayload.getNodeId();
		extractedConfirmedVerificationCards = controlComponentExtractedConfirmedVerificationCardsPayload.getExtractedConfirmedVerificationCards();
		final CryptoPrimitivesSignature signature = controlComponentExtractedConfirmedVerificationCardsPayload.getSignature();

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("encryptionGroup", mapper.readTree(mapper.writeValueAsString(encryptionGroup)));
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("nodeId", mapper.readTree(mapper.writeValueAsString(nodeId)));
		rootNode.set("extractedConfirmedVerificationCards", mapper.readTree(mapper.writeValueAsString(extractedConfirmedVerificationCards)));

		rootNode.set("signature", SerializationUtils.createSignatureNode(signature));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(controlComponentExtractedConfirmedVerificationCardsPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final ControlComponentExtractedConfirmedVerificationCardsPayload deserializedPayload = mapper.readValue(rootNode.toString(),
				ControlComponentExtractedConfirmedVerificationCardsPayload.class);
		assertEquals(controlComponentExtractedConfirmedVerificationCardsPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final ControlComponentExtractedConfirmedVerificationCardsPayload deserializedPayload =
				mapper.readValue(mapper.writeValueAsString(controlComponentExtractedConfirmedVerificationCardsPayload),
						ControlComponentExtractedConfirmedVerificationCardsPayload.class);

		assertEquals(controlComponentExtractedConfirmedVerificationCardsPayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidFields() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new ControlComponentExtractedConfirmedVerificationCardsPayload(null, electionEventId, nodeId,
								extractedConfirmedVerificationCards)),
				() -> assertThrows(FailedValidationException.class,
						() -> new ControlComponentExtractedConfirmedVerificationCardsPayload(encryptionGroup, "invalidElectionEventId", nodeId,
								extractedConfirmedVerificationCards)),
				() -> assertThrows(NullPointerException.class,
						() -> new ControlComponentExtractedConfirmedVerificationCardsPayload(encryptionGroup, null, nodeId,
								extractedConfirmedVerificationCards)),
				() -> assertThrows(IllegalArgumentException.class,
						() -> new ControlComponentExtractedConfirmedVerificationCardsPayload(encryptionGroup, electionEventId, -1,
								extractedConfirmedVerificationCards))
		);
	}
}
