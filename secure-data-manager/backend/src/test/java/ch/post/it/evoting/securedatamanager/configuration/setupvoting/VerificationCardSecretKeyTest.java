/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.SerializationUtils;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("A VerificationCardSecretKey")
class VerificationCardSecretKeyTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final Random random = RandomFactory.createRandom();
	private static VerificationCardSecretKey verificationCardSecretKey;
	private static ObjectNode rootNode;

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		// Create payload.
		final String electionEventId = random.genRandomBase16String(32).toLowerCase();
		final String verificationCardSetId = random.genRandomBase16String(32).toLowerCase();
		final String verificationCardId = random.genRandomBase16String(32).toLowerCase();

		verificationCardSecretKey = new VerificationCardSecretKey(electionEventId, verificationCardSetId, verificationCardId,
				SerializationUtils.getPrivateKey(), SerializationUtils.getGqGroup());

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("verificationCardSetId", mapper.readTree(mapper.writeValueAsString(verificationCardSetId)));
		rootNode.set("verificationCardId", mapper.readTree(mapper.writeValueAsString(verificationCardId)));
		rootNode.set("privateKey", mapper.readTree(mapper.writeValueAsString(SerializationUtils.getPrivateKey())));
		rootNode.set("gqGroup", mapper.readTree(mapper.writeValueAsString(SerializationUtils.getGqGroup())));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(verificationCardSecretKey);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final VerificationCardSecretKey deserializedPayload = mapper.readValue(rootNode.toString(), VerificationCardSecretKey.class);
		assertEquals(verificationCardSecretKey, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final VerificationCardSecretKey deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(verificationCardSecretKey), VerificationCardSecretKey.class);

		assertEquals(verificationCardSecretKey, deserializedPayload);
	}
}
