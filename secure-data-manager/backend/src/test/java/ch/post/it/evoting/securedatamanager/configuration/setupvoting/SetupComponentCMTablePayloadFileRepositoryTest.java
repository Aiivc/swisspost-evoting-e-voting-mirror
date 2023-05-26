/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.securedatamanager.commons.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@DisplayName("SetupComponentCMTablePayloadFileRepository")
class SetupComponentCMTablePayloadFileRepositoryTest {

	private static final String ELECTION_EVENT_ID = "8b733b29be224c01b4d1f82fe2a5fbea";
	private static final String CORRUPTED_ELECTION_EVENT_ID = "1b733b29be224c01b4d1f82fe2a5fbea";
	private static final String EMPTY_ELECTION_EVENT_ID = "2b733b29be224c01b4d1f82fe2a5fbea";
	private static final String VERIFICATION_CARD_SET_ID = "0b5bf763c0d44d66b775399d08ae4811";
	private static final String CORRUPTED_VERIFICATION_CARD_SET_ID = "1b5bf763c0d44d66b775399d08ae4811";
	private static final String NON_EXISTING_ID = "abcdef0123456789abcdef0123456789";

	private static ObjectMapper objectMapper;

	private static SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepository;

	@BeforeAll
	static void setUpAll() throws URISyntaxException {
		objectMapper = DomainObjectMapper.getNewInstance();
		final Path path = Paths.get(
				SetupComponentCMTablePayloadFileRepositoryTest.class.getResource("/returnCodesMappingTablePayloadFileRepositoryTest/").toURI());
		final PathResolver pathResolver = new PathResolver(path.toString());
		setupComponentCMTablePayloadFileRepository = new SetupComponentCMTablePayloadFileRepository(objectMapper, pathResolver);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepositoryTemp;

		private SetupComponentCMTablePayload setupComponentCMTablePayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(
					tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve("ONLINE/voteVerification").resolve(VERIFICATION_CARD_SET_ID));

			final PathResolver pathResolver = new PathResolver(tempDir.toString());
			setupComponentCMTablePayloadFileRepositoryTemp = new SetupComponentCMTablePayloadFileRepository(objectMapper, pathResolver);
		}

		@BeforeEach
		void setUp() {
			final Random random = RandomFactory.createRandom();
			final SortedMap<String, String> map = new TreeMap<>();
			map.put(random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH), random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH));

			// Create payload.
			setupComponentCMTablePayload = new SetupComponentCMTablePayload.Builder()
					.setElectionEventId(ELECTION_EVENT_ID)
					.setVerificationCardSetId(VERIFICATION_CARD_SET_ID)
					.setReturnCodesMappingTable(map)
					.build();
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

		@Test
		@DisplayName("invalid path throws UncheckedIOException")
		void invalidPath() {
			final PathResolver pathResolver = new PathResolver("invalidPath");
			final SetupComponentCMTablePayloadFileRepository repository = new SetupComponentCMTablePayloadFileRepository(
					DomainObjectMapper.getNewInstance(), pathResolver);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> repository.save(setupComponentCMTablePayload));

			final String errorMessage = String.format(
					"Unable to write the setup component CMTable payload file. [electionEventId: %s, verificationCardSetId: %s]",
					ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

	@Nested
	@DisplayName("calling findById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByIdTest {

		@Test
		@DisplayName("for existing payload returns it")
		void existingPayload() {
			assertTrue(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
					VERIFICATION_CARD_SET_ID).isPresent());
		}

		@Test
		@DisplayName("for not existing payload return empty optional")
		void nonExistingPayload() {
			assertAll(
					() -> assertFalse(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(NON_EXISTING_ID,
							VERIFICATION_CARD_SET_ID).isPresent()),
					() -> assertFalse(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
							NON_EXISTING_ID).isPresent())
			);
		}

		@Test
		@DisplayName("for corrupted payload throws UncheckedIOException")
		void corruptedPayload() {
			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(CORRUPTED_ELECTION_EVENT_ID,
							CORRUPTED_VERIFICATION_CARD_SET_ID));

			final String errorMessage = String.format(
					"Failed to deserialize setup component CMTable payload. [electionEventId: %s, verificationCardSetId: %s]",
					CORRUPTED_ELECTION_EVENT_ID, CORRUPTED_VERIFICATION_CARD_SET_ID);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

	@Nested
	@DisplayName("calling findAll")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindAllTest {

		@Test
		@DisplayName("for existing payload returns it")
		void existingPayload() {
			final List<SetupComponentCMTablePayload> result = setupComponentCMTablePayloadFileRepository.findAllByElectionEventId(
					ELECTION_EVENT_ID);
			assertEquals(1, result.size());
		}

		@Test
		@DisplayName("for empty verification card set folder returns empty")
		void emptyFolder() {
			final List<SetupComponentCMTablePayload> result = setupComponentCMTablePayloadFileRepository.findAllByElectionEventId(
					EMPTY_ELECTION_EVENT_ID);
			assertEquals(0, result.size());
		}

		@Test
		@DisplayName("for not existing payload return empty list")
		void nonExistingPayload() {
			final List<SetupComponentCMTablePayload> result = setupComponentCMTablePayloadFileRepository.findAllByElectionEventId(
					NON_EXISTING_ID);
			assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("for corrupted payload throws UncheckedIOException")
		void corruptedPayload() {
			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> setupComponentCMTablePayloadFileRepository.findAllByElectionEventId(CORRUPTED_ELECTION_EVENT_ID));

			final String errorMessage = String.format(
					"Failed to deserialize setup component CMTable payload. [electionEventId: %s, verificationCardSetId: %s]",
					CORRUPTED_ELECTION_EVENT_ID, CORRUPTED_VERIFICATION_CARD_SET_ID);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

}
