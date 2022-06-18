/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.mixnet.ConversionUtils.bigIntegerToHex;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.MapperSetUp;
import ch.post.it.evoting.domain.SerializationUtils;

@DisplayName("A ControlComponentlVCCSharePayload")
class ControlComponentlVCCSharePayloadTest extends MapperSetUp {

	private static final int LENGTH = 32;
	private static final Random random = RandomFactory.createRandom();

	private static final String electionEventId = random.genRandomBase16String(LENGTH).toLowerCase();
	private static final String verificationCardSetId = random.genRandomBase16String(LENGTH).toLowerCase();
	private static final String verificationCardId = random.genRandomBase16String(LENGTH).toLowerCase();
	private static final int NODE_ID = 1;
	private static final SecureRandom secureRandom = new SecureRandom();
	private static final byte[] randomBytes = new byte[10];

	private static ObjectNode rootNode;
	private static ControlComponentlVCCSharePayload controlComponentlVCCSharePayload;
	private static ConfirmationKey confirmationKey;
	private static GqGroup encryptionGroup;

	@BeforeAll
	static void setUpAll() {
		final String requestId = "5";
		encryptionGroup = SerializationUtils.getGqGroup();
		final GqElement longVoteCastCode = SerializationUtils.getLongChoiceCodes(1).get(0);
		final GqElement publicKey = SerializationUtils.getPublicKey().get(0);
		final ExponentiationProof exponentiationProof = SerializationUtils.createExponentiationProof();

		// Generate random bytes for signature content and create payload signature.
		secureRandom.nextBytes(randomBytes);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(randomBytes);

		// Create payload.
		final LongVoteCastReturnCodesShare payload = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId, verificationCardId,
				NODE_ID, longVoteCastCode, publicKey, exponentiationProof);

		final GqElement randomGqElement = new GqGroupGenerator(encryptionGroup).genMember();
		ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		confirmationKey = new ConfirmationKey(contextIds, randomGqElement);

		controlComponentlVCCSharePayload = new ControlComponentlVCCSharePayload(electionEventId, verificationCardSetId, verificationCardId, NODE_ID,
				encryptionGroup, payload, requestId, true, confirmationKey, signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.put("electionEventId", electionEventId);
		rootNode.put("verificationCardSetId", verificationCardSetId);
		rootNode.put("verificationCardId", verificationCardId);
		rootNode.put("nodeId", NODE_ID);

		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(encryptionGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final ObjectNode shareNode = mapper.createObjectNode();
		shareNode.put("electionEventId", electionEventId);
		shareNode.put("verificationCardSetId", verificationCardSetId);
		shareNode.put("verificationCardId", verificationCardId);
		shareNode.put("nodeId", NODE_ID);

		final JsonNode lvccNode = SerializationUtils.createLVCCNode(longVoteCastCode);
		shareNode.set("longVoteCastReturnCodeShare", lvccNode);

		shareNode.put("voterVoteCastReturnCodeGenerationPublicKey", bigIntegerToHex(publicKey.getValue()));

		final JsonNode exponentiationProofNode = SerializationUtils.createExponentiationProofNode(exponentiationProof);
		shareNode.set("exponentiationProof", exponentiationProofNode);

		rootNode.set("longVoteCastReturnCodesShare", shareNode);
		rootNode.put("requestId", requestId);

		final ObjectNode contextIdsNode = mapper.createObjectNode();
		contextIdsNode.put("electionEventId", electionEventId);
		contextIdsNode.put("verificationCardSetId", verificationCardSetId);
		contextIdsNode.put("verificationCardId", verificationCardId);

		final ObjectNode confirmationKeyNode = mapper.createObjectNode();
		confirmationKeyNode.set("contextIds", contextIdsNode);
		confirmationKeyNode.put("element", "0x" + confirmationKey.element().getValue().toString(16).toUpperCase());
		rootNode.set("confirmationKey", confirmationKeyNode);


		rootNode.put("isVerified", true);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(controlComponentlVCCSharePayload);

		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws JsonProcessingException {
		final ControlComponentlVCCSharePayload deserializedPayload = mapper.readValue(rootNode.toString(),
				ControlComponentlVCCSharePayload.class);

		assertEquals(controlComponentlVCCSharePayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws JsonProcessingException {
		final ControlComponentlVCCSharePayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(controlComponentlVCCSharePayload), ControlComponentlVCCSharePayload.class);

		assertEquals(controlComponentlVCCSharePayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized optional gives expected json")
	void serializePayloadOptional() throws JsonProcessingException {

		final ObjectNode rootNodeLocal = mapper.createObjectNode();
		rootNodeLocal.put("electionEventId", electionEventId);
		rootNodeLocal.put("verificationCardSetId", verificationCardSetId);
		rootNodeLocal.put("verificationCardId", verificationCardId);
		rootNodeLocal.put("nodeId", NODE_ID);

		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(encryptionGroup);
		rootNodeLocal.set("encryptionGroup", encryptionGroupNode);

		final String requestId = "5";

		rootNodeLocal.put("requestId", requestId);


		final ObjectNode contextIdsNode = mapper.createObjectNode();
		contextIdsNode.put("electionEventId", electionEventId);
		contextIdsNode.put("verificationCardSetId", verificationCardSetId);
		contextIdsNode.put("verificationCardId", verificationCardId);

		final ObjectNode confirmationKeyNode = mapper.createObjectNode();
		confirmationKeyNode.set("contextIds", contextIdsNode);
		confirmationKeyNode.put("element", "0x" + confirmationKey.element().getValue().toString(16).toUpperCase());
		rootNodeLocal.set("confirmationKey", confirmationKeyNode);

		rootNodeLocal.put("isVerified", false);


		// Generate random bytes for signature content and create payload signature.
		final byte[] randomBytes = new byte[10];
		secureRandom.nextBytes(randomBytes);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(randomBytes);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNodeLocal.set("signature", signatureNode);

		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload = new ControlComponentlVCCSharePayload(encryptionGroup, electionEventId,
				verificationCardSetId, verificationCardId, NODE_ID, requestId, confirmationKey, false);
		controlComponentlVCCSharePayload.setSignature(signature);
		final String serializedPayload = mapper.writeValueAsString(controlComponentlVCCSharePayload);

		assertEquals(rootNodeLocal.toString(), serializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized with optional gives original payload")
	void cycleOptional() throws JsonProcessingException {
		final ObjectNode rootNodeLocal = mapper.createObjectNode();
		rootNodeLocal.put("electionEventId", electionEventId);
		rootNodeLocal.put("verificationCardSetId", verificationCardSetId);
		rootNodeLocal.put("verificationCardId", verificationCardId);
		rootNodeLocal.put("nodeId", NODE_ID);

		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(encryptionGroup);
		rootNodeLocal.set("encryptionGroup", encryptionGroupNode);

		final String requestId = "5";

		rootNodeLocal.put("requestId", requestId);

		rootNodeLocal.put("isVerified", false);

		final ObjectNode contextIdsNode = mapper.createObjectNode();
		contextIdsNode.put("electionEventId", electionEventId);
		contextIdsNode.put("verificationCardSetId", verificationCardSetId);
		contextIdsNode.put("verificationCardId", verificationCardId);

		final ObjectNode confirmationKeyNode = mapper.createObjectNode();
		confirmationKeyNode.set("contextIds", contextIdsNode);
		confirmationKeyNode.put("element", "0x" + confirmationKey.element().getValue().toString(16).toUpperCase());
		rootNodeLocal.set("confirmationKey", confirmationKeyNode);

		// Generate random bytes for signature content and create payload signature.
		final byte[] randomBytes = new byte[10];
		secureRandom.nextBytes(randomBytes);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(randomBytes);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNodeLocal.set("signature", signatureNode);


		final ControlComponentlVCCSharePayload controlComponentlVCCSharePayload = new ControlComponentlVCCSharePayload(encryptionGroup, electionEventId,
				verificationCardSetId, verificationCardId, NODE_ID, requestId, confirmationKey, false);
		controlComponentlVCCSharePayload.setSignature(signature);

		final ControlComponentlVCCSharePayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(controlComponentlVCCSharePayload), ControlComponentlVCCSharePayload.class);

		assertEquals(controlComponentlVCCSharePayload, deserializedPayload);
	}

}
