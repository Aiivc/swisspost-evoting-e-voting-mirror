/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.domain.SerializationUtils;

@DisplayName("An electoralBoardKeyPairPayload")
class ElectoralBoardKeyPairPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private final static GqGroup encryptionGroup = SerializationUtils.getGqGroup();
	private static final String electionEventId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload;
	private static ElGamalMultiRecipientKeyPair electoralBoarKeyPair;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		final ElGamalMultiRecipientPrivateKey electoralBoardPrivateKey = SerializationUtils.getPrivateKey();
		final GqElement generator = SerializationUtils.getGqGroup().getGenerator();
		electoralBoarKeyPair = ElGamalMultiRecipientKeyPair.from(electoralBoardPrivateKey, generator);

		electoralBoardKeyPairPayload = new ElectoralBoardKeyPairPayload(encryptionGroup, electionEventId, electoralBoarKeyPair);

		final byte[] payloadHash = hashService.recursiveHash(electoralBoardKeyPairPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		electoralBoardKeyPairPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(encryptionGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("electoralBoardKeyPair", mapper.readTree(mapper.writeValueAsString(electoralBoarKeyPair)));
		rootNode.set("signature", SerializationUtils.createSignatureNode(signature));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(electoralBoardKeyPairPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final ElectoralBoardKeyPairPayload deserializedPayload = mapper.readValue(rootNode.toString(), ElectoralBoardKeyPairPayload.class);
		assertEquals(electoralBoardKeyPairPayload, deserializedPayload);
		assertEquals(electionEventId, electoralBoardKeyPairPayload.getElectionEventId());
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final ElectoralBoardKeyPairPayload deserializedPayload =
				mapper.readValue(mapper.writeValueAsString(electoralBoardKeyPairPayload), ElectoralBoardKeyPairPayload.class);

		assertEquals(electoralBoardKeyPairPayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidElectionEventContext() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new ElectoralBoardKeyPairPayload(null, electionEventId, electoralBoarKeyPair)),
				() -> assertThrows(NullPointerException.class,
						() -> new ElectoralBoardKeyPairPayload(encryptionGroup, null, electoralBoarKeyPair)),
				() -> assertThrows(FailedValidationException.class,
						() -> new ElectoralBoardKeyPairPayload(encryptionGroup, "invalidElectionEventId", electoralBoarKeyPair)),
				() -> assertThrows(NullPointerException.class,
						() -> new ElectoralBoardKeyPairPayload(encryptionGroup, electionEventId, null))
		);
	}
}
