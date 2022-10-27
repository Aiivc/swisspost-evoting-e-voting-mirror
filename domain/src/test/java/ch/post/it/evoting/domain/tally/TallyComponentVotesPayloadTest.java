/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.SerializationUtils;

class TallyComponentVotesPayloadTest {

	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private static final Random random = RandomFactory.createRandom();
	private static final Hash hash = HashFactory.createHash();
	private static ObjectNode rootNode;
	private static TallyComponentVotesPayload tallyComponentVotesPayload;

	@BeforeAll
	static void setUpAll() {
		// Create payload.
		final String electionEventId = random.genRandomBase16String(32).toLowerCase();
		final String ballotId = random.genRandomBase16String(32).toLowerCase();
		final String ballotBoxId = random.genRandomBase16String(32).toLowerCase();

		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final int desiredNumberOfPrimes = 3;
		final GroupVector<PrimeGqElement, GqGroup> primeGroupMembers =
				PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes);
		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> votes = GroupVector.of(GroupVector.from(primeGroupMembers),
				GroupVector.from(primeGroupMembers));

		final List<List<String>> actualSelectedVotingOptions = votes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream().map(v -> "124124aa-154153").toList()).toList();

		final List<List<String>> decodedWriteInVotes = votes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream().map(v -> "James Bond").toList()).toList();

		final TallyComponentVotesPayload payload = new TallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId, gqGroup, votes,
				actualSelectedVotingOptions, decodedWriteInVotes);
		final byte[] payloadHash = hash.recursiveHash(payload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		payload.setSignature(signature);

		tallyComponentVotesPayload = payload;

		// Create expected Json.
		rootNode = objectMapper.createObjectNode();

		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(gqGroup);
		rootNode.put("electionEventId", electionEventId);
		rootNode.put("ballotId", ballotId);
		rootNode.put("ballotBoxId", ballotBoxId);
		rootNode.set("encryptionGroup", encryptionGroupNode);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final JsonNode votesNode = SerializationUtils.createVotesNode(votes);
		rootNode.set("votes", votesNode);

		final JsonNode actualSelectedVotingOptionsNode = SerializationUtils.createActualSelectedVotingOptionsNode(actualSelectedVotingOptions);
		rootNode.set("actualSelectedVotingOptions", actualSelectedVotingOptionsNode);

		final JsonNode decodedWriteInVotesNode = SerializationUtils.createDecodedWriteInVotesNode(decodedWriteInVotes);
		rootNode.set("decodedWriteInVotes", decodedWriteInVotesNode);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = objectMapper.writeValueAsString(tallyComponentVotesPayload);

		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws JsonProcessingException {
		final TallyComponentVotesPayload deserializedPayload = objectMapper.readValue(rootNode.toString(),
				TallyComponentVotesPayload.class);

		assertEquals(tallyComponentVotesPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws JsonProcessingException {
		final TallyComponentVotesPayload deserializedPayload = objectMapper
				.readValue(objectMapper.writeValueAsString(tallyComponentVotesPayload), TallyComponentVotesPayload.class);

		assertEquals(tallyComponentVotesPayload, deserializedPayload);
	}
}
