/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.post.it.evoting.cryptoprimitives.internal.math.TestRandomService;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("CCRExponentiationProofsVerificationResultEntityKey")
class CCRExponentiationProofsVerificationResultEntityKeyTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final TestRandomService randomService = new TestRandomService();
	private static final int CHUNK_ID_BOUND = 100;
	private static final String UUID_FORMAT = "^[0-9A-F]{32}$";
	private static final String INVALID_FORMAT_MESSAGE = "The given string does not comply with the required format. [string: %s, format: %s].";
	private static final String NEGATIVE_CHUNK_ID_MESSAGE = "The chunkId must be positive.";

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		private String electionEventId;
		private String verificationCardSetId;
		private int chunkId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			chunkId = randomService.genRandomInteger(CHUNK_ID_BOUND);
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParams() {
			assertDoesNotThrow(() -> new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class,
					() -> new CCRExponentiationProofsVerificationResultEntityKey(null, verificationCardSetId, chunkId));
			assertThrowsExactly(NullPointerException.class,
					() -> new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, null, chunkId));
		}

		@ParameterizedTest(name = "electionEventId \"{0}\" throws FailedValidationException")
		@ValueSource(strings = { "", "not-a-uuid", "0123456789abcdef0123456789abcdef", "0123456789ABCDEF0123456789ABCDE" })
		void invalidElectionEventId(final String invalidId) {
			final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class,
					() -> new CCRExponentiationProofsVerificationResultEntityKey(invalidId, verificationCardSetId, chunkId));

			assertEquals(INVALID_FORMAT_MESSAGE.formatted(invalidId, UUID_FORMAT), exception.getMessage());
		}

		@ParameterizedTest(name = "verificationCardSetId \"{0}\" throws FailedValidationException")
		@ValueSource(strings = { "", "not-a-uuid", "0123456789abcdef0123456789abcdef", "0123456789ABCDEF0123456789ABCDE" })
		void invalidVerificationCardSetId(final String invalidId) {
			final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class,
					() -> new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, invalidId, chunkId));

			assertEquals(INVALID_FORMAT_MESSAGE.formatted(invalidId, UUID_FORMAT), exception.getMessage());
		}

		@ParameterizedTest(name = "chunkId {0} throws IllegalArgumentException")
		@ValueSource(ints = { -1, -42, Integer.MIN_VALUE })
		void negativeChunkId(final int negativeChunkId) {
			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
					() -> new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, negativeChunkId));

			assertEquals(NEGATIVE_CHUNK_ID_MESSAGE, exception.getMessage());
		}

		@Test
		@DisplayName("chunkId zero does not throw")
		void zeroChunkId() {
			assertDoesNotThrow(() -> new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, 0));
		}

		@Test
		@DisplayName("no arguments does not throw")
		void noArgs() {
			assertDoesNotThrow(() -> {
				new CCRExponentiationProofsVerificationResultEntityKey();
			});
		}
	}

	@Nested
	@DisplayName("equals called with")
	class EqualsTest {

		private String electionEventId;
		private String verificationCardSetId;
		private int chunkId;
		private CCRExponentiationProofsVerificationResultEntityKey key;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			chunkId = randomService.genRandomInteger(CHUNK_ID_BOUND);
			key = new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId);
		}

		@Test
		@DisplayName("a distinct instance holding the same values returns true")
		void sameValues() {
			final CCRExponentiationProofsVerificationResultEntityKey other =
					new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId);

			assertEquals(key, other);
		}

		@Test
		@DisplayName("a different electionEventId returns false")
		void differentElectionEventId() {
			final CCRExponentiationProofsVerificationResultEntityKey other =
					new CCRExponentiationProofsVerificationResultEntityKey(uuidGenerator.generate(), verificationCardSetId, chunkId);

			assertNotEquals(key, other);
		}

		@Test
		@DisplayName("a different verificationCardSetId returns false")
		void differentVerificationCardSetId() {
			final CCRExponentiationProofsVerificationResultEntityKey other =
					new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, uuidGenerator.generate(), chunkId);

			assertNotEquals(key, other);
		}

		@Test
		@DisplayName("a different chunkId returns false")
		void differentChunkId() {
			final CCRExponentiationProofsVerificationResultEntityKey other =
					new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId + 1);

			assertNotEquals(key, other);
		}

		@Test
		@DisplayName("null returns false")
		void nullObject() {
			assertNotEquals(null, key);
		}

		@Test
		@DisplayName("an instance of another type returns false")
		void differentType() {
			assertNotEquals(new Object(), key);
		}
	}

	@Nested
	@DisplayName("hashCode called on")
	class HashCodeTest {

		private String electionEventId;
		private String verificationCardSetId;
		private int chunkId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			chunkId = randomService.genRandomInteger(CHUNK_ID_BOUND);
		}

		@Test
		@DisplayName("distinct instances holding the same values returns the same value")
		void sameValues() {
			final CCRExponentiationProofsVerificationResultEntityKey key =
					new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId);
			final CCRExponentiationProofsVerificationResultEntityKey other =
					new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId);

			assertEquals(key.hashCode(), other.hashCode());
		}
	}

	@Nested
	@DisplayName("serialization")
	class SerializationTest {

		private String electionEventId;
		private String verificationCardSetId;
		private int chunkId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			chunkId = randomService.genRandomInteger(CHUNK_ID_BOUND);
		}

		@Test
		@DisplayName("round-trip preserves equality")
		void roundTripPreservesEquality() throws Exception {
			final CCRExponentiationProofsVerificationResultEntityKey key =
					new CCRExponentiationProofsVerificationResultEntityKey(electionEventId, verificationCardSetId, chunkId);

			final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			try (final ObjectOutputStream objectOutputStream = new ObjectOutputStream(outputStream)) {
				objectOutputStream.writeObject(key);
			}

			try (final ObjectInputStream objectInputStream = new ObjectInputStream(new ByteArrayInputStream(outputStream.toByteArray()))) {
				final CCRExponentiationProofsVerificationResultEntityKey deserialized =
						(CCRExponentiationProofsVerificationResultEntityKey) objectInputStream.readObject();

				assertEquals(key, deserialized);
				assertEquals(key.hashCode(), deserialized.hashCode());
			}
		}
	}

}
