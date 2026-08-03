/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("EncryptedAbstentionVector")
class EncryptedAbstentionVectorTest {

	private static final int RANDOM_BYTE_LENGTH = 32;
	private static final Random random = RandomFactory.createRandom();
	private static final Base64 base64 = BaseEncodingFactory.createBase64();

	@Test
	@DisplayName("serialization round-trip preserves value")
	void serializationRoundTrip() {
		final ImmutableByteArray randomBytes = random.randomBytes(RANDOM_BYTE_LENGTH);
		final String value = base64.base64Encode(randomBytes);
		final EncryptedAbstentionVector original = new EncryptedAbstentionVector(value);

		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(original);

		// The @JsonValue serializes as a plain quoted string, not {"value":"..."}.
		assertEquals("\"%s\"".formatted(value), json);

		final EncryptedAbstentionVector deserialized = jsonMapper.readValue(json, EncryptedAbstentionVector.class);
		assertEquals(original, deserialized);
	}

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		private String value;

		@BeforeEach
		void setUp() {
			final ImmutableByteArray randomBytes = random.randomBytes(RANDOM_BYTE_LENGTH);
			value = base64.base64Encode(randomBytes);
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new EncryptedAbstentionVector(null));
		}

		@Test
		@DisplayName("non-Base64 value throws FailedValidationException")
		void invalidBase64() {
			assertThrows(FailedValidationException.class, () -> new EncryptedAbstentionVector("not-valid-base64!@#"));
		}

		@Test
		@DisplayName("valid Base64 value does not throw")
		void validParams() {
			final EncryptedAbstentionVector encryptedAbstentionVector = assertDoesNotThrow(() -> new EncryptedAbstentionVector(value));
			assertEquals(value, encryptedAbstentionVector.value());
		}
	}

}
