/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.setup.process.SetupPathResolver;

@DisplayName("SetupComponentCMTablePayloadFileRepository")
class SetupComponentCMTablePayloadFileRepositoryTest {

	private static final String ELECTION_EVENT_ID = "8B733B29BE224C01B4D1F82FE2A5FBEA";
	private static final String CORRUPTED_ELECTION_EVENT_ID = "1B733B29BE224C01B4D1F82FE2A5FBEA";
	private static final String VERIFICATION_CARD_SET_ID = "0B5BF763C0D44D66B775399D08AE4811";
	private static final String EMPTY_ELECTION_EVENT_ID = "2B733B29BE224C01B4D1F82FE2A5FBEA";
	private static final String NON_EXISTING_ID = "ABCDEF0123456789ABCDEF0123456789";
	private static final String INVALID_ID = "invalidId";
	private static final int CHUNK_COUNT = 2;

	private static JsonMapper mapper;
	private static SetupComponentCMTablePayload chunkZeroPayload;
	private static Path chunkZeroPath;
	private static SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepository;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		mapper = DomainJsonMapper.getNewInstance();
		final Path emptyPath = Path.of("");
		final PathResolver pathResolver = new SetupPathResolver(tempDir, emptyPath, emptyPath, emptyPath, emptyPath);
		setupComponentCMTablePayloadFileRepository = new SetupComponentCMTablePayloadFileRepository(mapper, pathResolver);

		chunkZeroPayload = generatePayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, 0);
		chunkZeroPath = setupComponentCMTablePayloadFileRepository.save(chunkZeroPayload);
		for (int chunkId = 1; chunkId < CHUNK_COUNT; chunkId++) {
			setupComponentCMTablePayloadFileRepository.save(generatePayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, chunkId));
		}

		// The verification card set of the empty election event contains no payload at all.
		pathResolver.resolveVerificationCardSetPath(EMPTY_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);

		final Path corruptedPayloadPath = pathResolver.resolveVerificationCardSetPath(CORRUPTED_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)
				.resolve("setupComponentCMTablePayload.0.json");
		Files.writeString(corruptedPayloadPath, "not-json");
	}

	private static SetupComponentCMTablePayload generatePayload(final String electionEventId, final String verificationCardSetId, final int chunkId) {

		final Random random = RandomFactory.createRandom();
		final Alphabet base64Alphabet = Base64Alphabet.getInstance();
		final ImmutableMap<String, String> returnCodesMappingTable = ImmutableMap.of(
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet),
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet)
		);

		return new SetupComponentCMTablePayload.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setChunkId(chunkId)
				.setReturnCodesMappingTable(returnCodesMappingTable)
				.build();
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private SetupComponentCMTablePayload setupComponentCMTablePayload;
		private SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepositoryTemp;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			final Path emptyPath = Path.of("");
			final PathResolver pathResolver = new SetupPathResolver(tempDir, emptyPath, emptyPath, emptyPath, emptyPath);
			setupComponentCMTablePayloadFileRepositoryTemp = new SetupComponentCMTablePayloadFileRepository(mapper, pathResolver);
		}

		@BeforeEach
		void setUp() {
			setupComponentCMTablePayload = generatePayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, 0);
		}

		@Test
		@DisplayName("valid payload creates file")
		void save() {
			final Path savedPath = setupComponentCMTablePayloadFileRepositoryTemp.save(setupComponentCMTablePayload);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null payload throws NullPointerException")
		void saveNullPayload() {
			assertThrows(NullPointerException.class, () -> setupComponentCMTablePayloadFileRepositoryTemp.save(null));
		}

	}

	@Nested
	@DisplayName("calling findByElectionEventIdAndVerificationCardSetId with")
	class FindByElectionEventIdAndVerificationCardSetIdTest {

		@ParameterizedTest(name = "chunk id {0} returns the corresponding payload")
		@ValueSource(ints = { 0, 1 })
		void existingPayload(final int chunkId) {
			final Optional<SetupComponentCMTablePayload> payload = setupComponentCMTablePayloadFileRepository
					.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, chunkId);

			assertTrue(payload.isPresent());
			assertAll(
					() -> assertEquals(ELECTION_EVENT_ID, payload.get().getElectionEventId()),
					() -> assertEquals(VERIFICATION_CARD_SET_ID, payload.get().getVerificationCardSetId()),
					() -> assertEquals(chunkId, payload.get().getChunkId())
			);
		}

		@Test
		@DisplayName("existing payload returns the persisted content")
		void existingPayloadContent() {
			final Optional<SetupComponentCMTablePayload> payload = setupComponentCMTablePayloadFileRepository
					.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, 0);

			assertEquals(Optional.of(chunkZeroPayload), payload);
		}

		@Test
		@DisplayName("not existing payload returns empty optional")
		void nonExistingPayload() {
			assertAll(
					() -> assertFalse(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(NON_EXISTING_ID,
							VERIFICATION_CARD_SET_ID, 0).isPresent()),
					() -> assertFalse(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
							NON_EXISTING_ID, 0).isPresent()),
					() -> assertFalse(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
							VERIFICATION_CARD_SET_ID, CHUNK_COUNT).isPresent())
			);
		}

		@Test
		@DisplayName("corrupted payload throws JacksonException")
		void corruptedPayload() {
			assertThrows(JacksonException.class,
					() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(CORRUPTED_ELECTION_EVENT_ID,
							VERIFICATION_CARD_SET_ID, 0));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(null,
									VERIFICATION_CARD_SET_ID, 0)),
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID, null,
									0))
			);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(INVALID_ID,
									VERIFICATION_CARD_SET_ID, 0)),
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
									INVALID_ID, 0))
			);
		}

		@ParameterizedTest(name = "negative chunk id {0} throws IllegalArgumentException")
		@ValueSource(ints = { -1, Integer.MIN_VALUE })
		void negativeChunkId(final int chunkId) {
			assertThrows(IllegalArgumentException.class,
					() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
							VERIFICATION_CARD_SET_ID, chunkId));
		}

	}

	@Nested
	@DisplayName("calling getPayloadSize with")
	class GetPayloadSizeTest {

		@Test
		@DisplayName("existing payload returns the size of the first chunk file")
		void existingPayload() throws IOException {
			assertEquals(Files.size(chunkZeroPath),
					setupComponentCMTablePayloadFileRepository.getPayloadSize(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("not existing payload throws IllegalStateException")
		void nonExistingPayload() {
			assertThrows(IllegalStateException.class,
					() -> setupComponentCMTablePayloadFileRepository.getPayloadSize(EMPTY_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadFileRepository.getPayloadSize(null, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadFileRepository.getPayloadSize(ELECTION_EVENT_ID, null))
			);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadFileRepository.getPayloadSize(INVALID_ID, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadFileRepository.getPayloadSize(ELECTION_EVENT_ID, INVALID_ID))
			);
		}

	}

	@Nested
	@DisplayName("calling count with")
	class CountTest {

		@Test
		@DisplayName("existing payloads returns the number of chunks")
		void existingPayloads() {
			assertEquals(CHUNK_COUNT, setupComponentCMTablePayloadFileRepository.count(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("no payload returns zero")
		void noPayload() {
			assertEquals(0, setupComponentCMTablePayloadFileRepository.count(EMPTY_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadFileRepository.count(null, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadFileRepository.count(ELECTION_EVENT_ID, null))
			);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadFileRepository.count(INVALID_ID, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadFileRepository.count(ELECTION_EVENT_ID, INVALID_ID))
			);
		}

	}

}
