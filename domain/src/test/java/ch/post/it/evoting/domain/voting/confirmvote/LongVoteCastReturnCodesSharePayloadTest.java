/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.mixnet.ConversionUtils.bigIntegerToHex;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.security.SecureRandom;
import java.security.cert.X509Certificate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.MapperSetUp;
import ch.post.it.evoting.domain.SerializationUtils;

@DisplayName("A LongVoteCastReturnCodesSharePayload")
class LongVoteCastReturnCodesSharePayloadTest extends MapperSetUp {

	private static final String electionEventId = "1";
	private static final String verificationCardSetId = "2";
	private static final String verificationCardId = "3";
	private static final int NODE_ID = 1;
	private static final SecureRandom secureRandom = new SecureRandom();
	private static final byte[] randomBytes = new byte[10];

	private static ObjectNode rootNode;
	private static LongVoteCastReturnCodesSharePayload longVoteCastReturnCodesSharePayload;

	@BeforeAll
	static void setUpAll() {
		final String requestId = "5";
		final GqGroup gqGroup = SerializationUtils.getGqGroup();
		final GqElement longVoteCastCode = SerializationUtils.getLongChoiceCodes(1).get(0);
		final GqElement publicKey = SerializationUtils.getPublicKey().get(0);
		final ExponentiationProof exponentiationProof = SerializationUtils.createExponentiationProof();

		// Generate random bytes for signature content and create payload signature.
		secureRandom.nextBytes(randomBytes);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(randomBytes,
				new X509Certificate[] { certificate });

		// Create payload.
		final LongVoteCastReturnCodesShare payload = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId, verificationCardId,
				NODE_ID, longVoteCastCode, publicKey, exponentiationProof);

		longVoteCastReturnCodesSharePayload = new LongVoteCastReturnCodesSharePayload(gqGroup, payload, requestId, signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();

		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(gqGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final ObjectNode payloadNode = mapper.createObjectNode();
		payloadNode.put("electionEventId", electionEventId);
		payloadNode.put("verificationCardSetId", verificationCardSetId);
		payloadNode.put("verificationCardId", verificationCardId);
		payloadNode.put("nodeId", NODE_ID);

		final JsonNode lvccNode = SerializationUtils.createLVCCNode(longVoteCastCode);
		payloadNode.set("longVoteCastReturnCodeShare", lvccNode);

		payloadNode.put("voterVoteCastReturnCodeGenerationPublicKey", bigIntegerToHex(publicKey.getValue()));

		final JsonNode exponentiationProofNode = SerializationUtils.createExponentiationProofNode(exponentiationProof);
		payloadNode.set("exponentiationProof", exponentiationProofNode);

		rootNode.set("longVoteCastReturnCodesShare", payloadNode);
		rootNode.put("requestId", requestId);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(longVoteCastReturnCodesSharePayload);

		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws JsonProcessingException {
		final LongVoteCastReturnCodesSharePayload deserializedPayload = mapper.readValue(rootNode.toString(),
				LongVoteCastReturnCodesSharePayload.class);

		assertEquals(longVoteCastReturnCodesSharePayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws JsonProcessingException {
		final LongVoteCastReturnCodesSharePayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(longVoteCastReturnCodesSharePayload), LongVoteCastReturnCodesSharePayload.class);

		assertEquals(longVoteCastReturnCodesSharePayload, deserializedPayload);
	}

}
