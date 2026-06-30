/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

@DisplayName("EncryptedAbstentionVectorConverter")
class EncryptedAbstentionVectorConverterTest {

	private static final int RANDOM_BYTE_LENGTH = 32;
	private static final Random random = RandomFactory.createRandom();
	private static final Base64 base64 = BaseEncodingFactory.createBase64();

	private static EncryptedAbstentionVectorConverter converter;

	@BeforeAll
	static void setUpAll() {
		converter = new EncryptedAbstentionVectorConverter();
	}

	@Test
	@DisplayName("round-trip conversion preserves value")
	void cycle() {
		final ImmutableByteArray randomBytes = random.randomBytes(RANDOM_BYTE_LENGTH);
		final String value = base64.base64Encode(randomBytes);
		final EncryptedAbstentionVector original = new EncryptedAbstentionVector(value);

		final String dbColumn = converter.convertToDatabaseColumn(original);
		final EncryptedAbstentionVector restored = converter.convertToEntityAttribute(dbColumn);

		assertEquals(original, restored);
	}

	@Nested
	@DisplayName("convertToDatabaseColumn with")
	class ConvertToDatabaseColumnTest {

		private EncryptedAbstentionVector encryptedAbstentionVector;

		@BeforeEach
		void setUp() {
			final ImmutableByteArray randomBytes = random.randomBytes(RANDOM_BYTE_LENGTH);
			final String value = base64.base64Encode(randomBytes);
			encryptedAbstentionVector = new EncryptedAbstentionVector(value);
		}

		@Test
		@DisplayName("null parameter returns null")
		void nullParams() {
			assertNull(converter.convertToDatabaseColumn(null));
		}

		@Test
		@DisplayName("valid parameter returns inner value")
		void validParams() {
			final String result = assertDoesNotThrow(() -> converter.convertToDatabaseColumn(encryptedAbstentionVector));
			assertEquals(encryptedAbstentionVector.value(), result);
		}
	}

	@Nested
	@DisplayName("convertToEntityAttribute with")
	class ConvertToEntityAttributeTest {

		private String value;

		@BeforeEach
		void setUp() {
			final ImmutableByteArray randomBytes = random.randomBytes(RANDOM_BYTE_LENGTH);
			value = base64.base64Encode(randomBytes);
		}

		@Test
		@DisplayName("null parameter returns null")
		void nullParams() {
			assertNull(converter.convertToEntityAttribute(null));
		}

		@Test
		@DisplayName("valid parameter returns EncryptedAbstentionVector")
		void validParams() {
			final EncryptedAbstentionVector result = assertDoesNotThrow(() -> converter.convertToEntityAttribute(value));
			assertEquals(value, result.value());
		}
	}
}
