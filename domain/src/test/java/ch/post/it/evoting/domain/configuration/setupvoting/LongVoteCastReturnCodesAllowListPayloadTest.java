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

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.SerializationUtils;

@DisplayName("A longVoteCastReturnCodesAllowListPayload")
class LongVoteCastReturnCodesAllowListPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private static final String electionEventId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static final String verificationCardSetId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static final List<String> longVoteCastReturnCodesAllowList = Collections.singletonList("singleElement");
	private static LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload;
	private static CryptoPrimitivesPayloadSignature signature;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		longVoteCastReturnCodesAllowListPayload = new LongVoteCastReturnCodesAllowListPayload(electionEventId, verificationCardSetId,
				longVoteCastReturnCodesAllowList);

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		longVoteCastReturnCodesAllowListPayload.setSignature(signature);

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
		final String serializedPayload = mapper.writeValueAsString(longVoteCastReturnCodesAllowListPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected result")
	void deserializePayload() throws IOException {
		final LongVoteCastReturnCodesAllowListPayload deserializedPayload = mapper.readValue(rootNode.toString(),
				LongVoteCastReturnCodesAllowListPayload.class);
		assertEquals(longVoteCastReturnCodesAllowListPayload, deserializedPayload);
		assertEquals(electionEventId, longVoteCastReturnCodesAllowListPayload.getElectionEventId());
		assertEquals(longVoteCastReturnCodesAllowList, longVoteCastReturnCodesAllowListPayload.getLongVoteCastReturnCodesAllowList());
		assertEquals(signature, longVoteCastReturnCodesAllowListPayload.getSignature());
	}

	@Test
	@DisplayName("serialized then deserialized gives original object")
	void cycle() throws IOException {
		final LongVoteCastReturnCodesAllowListPayload deserializedPayload = mapper.readValue(
				mapper.writeValueAsString(longVoteCastReturnCodesAllowListPayload), LongVoteCastReturnCodesAllowListPayload.class);

		assertEquals(longVoteCastReturnCodesAllowListPayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidElectionEventContext() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(null, verificationCardSetId, longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload("invalidElectionEventId", verificationCardSetId,
								longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, null, longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, "invalidVerificationCardSetId",
								longVoteCastReturnCodesAllowList, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, verificationCardSetId, null, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, verificationCardSetId, longVoteCastReturnCodesAllowList,
								null)),

				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(null, verificationCardSetId, longVoteCastReturnCodesAllowList)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload("invalidElectionEventId", verificationCardSetId,
								longVoteCastReturnCodesAllowList)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, null, longVoteCastReturnCodesAllowList)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, "invalidVerificationCardSetId",
								longVoteCastReturnCodesAllowList)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListPayload(electionEventId, verificationCardSetId, null)));
	}

	@Test
	@DisplayName("equals give expected result")
	void testEquality() {
		final LongVoteCastReturnCodesAllowListPayload same = new LongVoteCastReturnCodesAllowListPayload(electionEventId, verificationCardSetId,
				longVoteCastReturnCodesAllowList, signature);
		final LongVoteCastReturnCodesAllowListPayload different = new LongVoteCastReturnCodesAllowListPayload(
				CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(), verificationCardSetId,
				longVoteCastReturnCodesAllowList, signature);

		assertAll(
				() -> assertEquals(longVoteCastReturnCodesAllowListPayload, longVoteCastReturnCodesAllowListPayload),
				() -> assertEquals(longVoteCastReturnCodesAllowListPayload, same),
				() -> assertNotEquals(longVoteCastReturnCodesAllowListPayload, different),
				() -> assertNotEquals(null, longVoteCastReturnCodesAllowListPayload),
				() -> assertNotEquals(1L, longVoteCastReturnCodesAllowListPayload),
				() -> assertEquals(longVoteCastReturnCodesAllowListPayload.hashCode(), same.hashCode())
		);
	}
}
