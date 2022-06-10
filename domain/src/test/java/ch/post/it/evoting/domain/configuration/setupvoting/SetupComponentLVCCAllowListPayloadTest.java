/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.domain.SerializationUtils;

@DisplayName("A setupComponentLVCCAllowListPayload")
class SetupComponentLVCCAllowListPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private static final String electionEventId = new RandomService().genRandomBase16String(32).toLowerCase();
	private static final String verificationCardSetId = new RandomService().genRandomBase16String(32).toLowerCase();
	private static final List<String> longVoteCastReturnCodesAllowList = Collections.singletonList("singleElement");
	private static SetupComponentLVCCAllowListPayload setupComponentLVCCAllowListPayload;
	private static CryptoPrimitivesPayloadSignature signature;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		setupComponentLVCCAllowListPayload = new SetupComponentLVCCAllowListPayload(electionEventId, verificationCardSetId,
				longVoteCastReturnCodesAllowList);

		byte[] payloadHash = hashService.recursiveHash(setupComponentLVCCAllowListPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		setupComponentLVCCAllowListPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("verificationCardSetId", mapper.readTree(mapper.writeValueAsString(verificationCardSetId)));
		rootNode.set("longVoteCastReturnCodesAllowList", mapper.readTree(mapper.writeValueAsString(longVoteCastReturnCodesAllowList)));
		rootNode.set("signature", mapper.readTree(mapper.writeValueAsString(signature)));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(setupComponentLVCCAllowListPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected result")
	void deserializePayload() throws IOException {
		final SetupComponentLVCCAllowListPayload deserializedPayload = mapper.readValue(rootNode.toString(),
				SetupComponentLVCCAllowListPayload.class);
		assertEquals(setupComponentLVCCAllowListPayload, deserializedPayload);
		assertEquals(electionEventId, setupComponentLVCCAllowListPayload.getElectionEventId());
		assertEquals(longVoteCastReturnCodesAllowList, setupComponentLVCCAllowListPayload.getLongVoteCastReturnCodesAllowList());
		assertEquals(signature, setupComponentLVCCAllowListPayload.getSignature());
	}

	@Test
	@DisplayName("serialized then deserialized gives original object")
	void cycle() throws IOException {
		final SetupComponentLVCCAllowListPayload deserializedPayload = mapper.readValue(
				mapper.writeValueAsString(setupComponentLVCCAllowListPayload), SetupComponentLVCCAllowListPayload.class);

		assertEquals(setupComponentLVCCAllowListPayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidElectionEventContext() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(null, verificationCardSetId, longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(FailedValidationException.class,
						() -> new SetupComponentLVCCAllowListPayload("invalidElectionEventId", verificationCardSetId,
								longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, null, longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(FailedValidationException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, "invalidVerificationCardSetId",
								longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, verificationCardSetId, null, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, verificationCardSetId, longVoteCastReturnCodesAllowList,
								null)),

				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(null, verificationCardSetId, longVoteCastReturnCodesAllowList)),
				() -> assertThrows(FailedValidationException.class,
						() -> new SetupComponentLVCCAllowListPayload("invalidElectionEventId", verificationCardSetId,
								longVoteCastReturnCodesAllowList)),
				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, null, longVoteCastReturnCodesAllowList)),
				() -> assertThrows(FailedValidationException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, "invalidVerificationCardSetId",
								longVoteCastReturnCodesAllowList)),
				() -> assertThrows(NullPointerException.class,
						() -> new SetupComponentLVCCAllowListPayload(electionEventId, verificationCardSetId, null)));
	}

	@Test
	@DisplayName("equals give expected result")
	void testEquality() {
		final SetupComponentLVCCAllowListPayload same = new SetupComponentLVCCAllowListPayload(electionEventId, verificationCardSetId,
				longVoteCastReturnCodesAllowList, signature);
		final SetupComponentLVCCAllowListPayload different = new SetupComponentLVCCAllowListPayload(
				new RandomService().genRandomBase16String(32).toLowerCase(), verificationCardSetId,
				longVoteCastReturnCodesAllowList, signature);

		assertAll(
				() -> assertEquals(setupComponentLVCCAllowListPayload, setupComponentLVCCAllowListPayload),
				() -> assertEquals(setupComponentLVCCAllowListPayload, same),
				() -> assertNotEquals(setupComponentLVCCAllowListPayload, different),
				() -> assertNotEquals(null, setupComponentLVCCAllowListPayload),
				() -> assertNotEquals(1L, setupComponentLVCCAllowListPayload),
				() -> assertEquals(setupComponentLVCCAllowListPayload.hashCode(), same.hashCode())
		);
	}
}
