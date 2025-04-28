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
import ch.post.it.evoting.domain.generators.DisputeResolverConfirmedVotesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A disputeResolverConfirmedVotesPayload")
class DisputeResolverConfirmedVotesPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

	private static DisputeResolverConfirmedVotesPayload disputeResolverConfirmedVotesPayload;
	private static String electionEventId;
	private static ImmutableList<String> confirmedVerificationCardIds;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		final DisputeResolverConfirmedVotesPayloadGenerator generator = new DisputeResolverConfirmedVotesPayloadGenerator();
		disputeResolverConfirmedVotesPayload = generator.generate();
		electionEventId = disputeResolverConfirmedVotesPayload.getElectionEventId();
		confirmedVerificationCardIds = disputeResolverConfirmedVotesPayload.getConfirmedVerificationCardIds();
		final CryptoPrimitivesSignature signature = disputeResolverConfirmedVotesPayload.getSignature();

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("confirmedVerificationCardIds", mapper.readTree(mapper.writeValueAsString(confirmedVerificationCardIds)));

		rootNode.set("signature", SerializationUtils.createSignatureNode(signature));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(disputeResolverConfirmedVotesPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final DisputeResolverConfirmedVotesPayload deserializedPayload = mapper.readValue(rootNode.toString(),
				DisputeResolverConfirmedVotesPayload.class);
		assertEquals(disputeResolverConfirmedVotesPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final DisputeResolverConfirmedVotesPayload deserializedPayload =
				mapper.readValue(mapper.writeValueAsString(disputeResolverConfirmedVotesPayload),
						DisputeResolverConfirmedVotesPayload.class);

		assertEquals(disputeResolverConfirmedVotesPayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidFields() {
		assertAll(
				() -> assertThrows(FailedValidationException.class,
						() -> new DisputeResolverConfirmedVotesPayload("invalidId", confirmedVerificationCardIds)),
				() -> assertThrows(NullPointerException.class,
						() -> new DisputeResolverConfirmedVotesPayload(null, confirmedVerificationCardIds)),
				() -> assertThrows(NullPointerException.class,
						() -> new DisputeResolverConfirmedVotesPayload(electionEventId, null))
		);
	}

	@Test
	@DisplayName("constructed with empty verification card ids throws an exception")
	void testEmptyConfirmedVerificationCardIds() {
		final ImmutableList<String> emptyList = ImmutableList.emptyList();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DisputeResolverConfirmedVotesPayload(electionEventId, emptyList));

		final String expected = "The confirmed verification card ids must not be empty.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("constructed with duplicated verification card ids throws an exception")
	void testDuplicatedConfirmedVerificationCardIds() {
		final ImmutableList<String> duplicatedIds = ImmutableList.of(confirmedVerificationCardIds.getFirst(),
				confirmedVerificationCardIds.getFirst());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DisputeResolverConfirmedVotesPayload(electionEventId, duplicatedIds));

		final String expected = "The confirmed verification card ids must be unique.";
		assertEquals(expected, exception.getMessage());
	}
}
