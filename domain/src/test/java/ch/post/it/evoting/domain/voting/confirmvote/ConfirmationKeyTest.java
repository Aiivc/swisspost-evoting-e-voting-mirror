/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

class ConfirmationKeyTest extends MapperSetUp {

	private ContextIds contextIds;
	private GqGroup gqGroup;
	private GqElement element;
	private ConfirmationKey confirmationKey;
	private ObjectNode rootNode;

	@BeforeEach
	void setup() {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		final String electionEventId = uuidGenerator.generate();
		final String verificationCardSetId = uuidGenerator.generate();
		final String verificationCardId = uuidGenerator.generate();
		contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		gqGroup = GroupTestData.getGqGroup();
		element = new GqGroupGenerator(gqGroup).genMember();

		confirmationKey = new ConfirmationKey(contextIds, element);

		rootNode = mapper.createObjectNode();
		final JsonNode contextIdsNode = mapper.readTree(mapper.writeValueAsString(contextIds));
		rootNode.set("contextIds", contextIdsNode);
		final JsonNode elementNode = mapper.readTree(mapper.writeValueAsString(element));
		rootNode.set("element", elementNode);
	}

	@Test
	@DisplayName("constructing a ConfirmationKey with null parameters throws a NullPointerException")
	void constructWithNullParameters() {
		assertThrows(NullPointerException.class, () -> new ConfirmationKey(null, element));
		assertThrows(NullPointerException.class, () -> new ConfirmationKey(contextIds, null));
	}

	@Test
	@DisplayName("serializing a ConfirmationKey gives the expected json")
	void serializeConfirmationKey() {
		final String serializedConfirmationKey = mapper.writeValueAsString(confirmationKey);
		assertEquals(rootNode.toString(), serializedConfirmationKey);
	}

	@Test
	@DisplayName("deserializing a ConfirmationKey gives the expected ConfirmationKey")
	void deserializeConfirmationKey() {
		final ConfirmationKey deserializedConfirmationKey = mapper.readerFor(ConfirmationKey.class).withAttribute("group", gqGroup)
				.readValue(rootNode.toString());
		assertEquals(confirmationKey, deserializedConfirmationKey);
	}

	@Test
	@DisplayName("serializing then deserializing a ConfirmationKey gives the original ConfirmationKey")
	void cycle() {
		final String serializedConfirmationKey = mapper.writeValueAsString(confirmationKey);
		final ConfirmationKey deserializedConfirmationKey = mapper.readerFor(ConfirmationKey.class).withAttribute("group", gqGroup)
				.readValue(serializedConfirmationKey);
		assertEquals(confirmationKey, deserializedConfirmationKey);
	}
}
