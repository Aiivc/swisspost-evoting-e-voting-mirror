/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContextPayloadUtils.genElectionEventContextPayload;
import static ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadFileRepository.PAYLOAD_FILE_NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("ElectionEventContextPayloadFileRepository")
class ElectionEventContextPayloadFileRepositoryTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	protected static GqGroup gqGroup;
	private static ObjectMapper objectMapper;
	private static String electionEventId;
	private static String unsignedElectionEventId;
	private static ElectionEventContextPayloadFileRepository electionEventContextPayloadFileRepository;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {
		objectMapper = DomainObjectMapper.getNewInstance();
		gqGroup = GroupTestData.getLargeGqGroup();

		final ElectionEventContextPayload electionEventContextPayload = genElectionEventContextPayload();
		electionEventContextPayload.setSignature(new CryptoPrimitivesSignature(createHash().recursiveHash(electionEventContextPayload)));
		electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();

		final ElectionEventContextPayload unsignedElectionEventContextPayload = genElectionEventContextPayload();
		unsignedElectionEventId = unsignedElectionEventContextPayload.getElectionEventContext().electionEventId();

		Files.createDirectories(tempDir.resolve("sdm/config").resolve(electionEventId));
		Files.createDirectories(tempDir.resolve("sdm/config").resolve(unsignedElectionEventId));

		final PathResolver pathResolver = new PathResolver(tempDir.toString(), Path.of(""));

		electionEventContextPayloadFileRepository = new ElectionEventContextPayloadFileRepository(objectMapper, pathResolver);

		electionEventContextPayloadFileRepository.save(electionEventContextPayload);
		electionEventContextPayloadFileRepository.save(unsignedElectionEventContextPayload);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private ElectionEventContextPayloadFileRepository electionEventContextPayloadFileRepositoryTemp;

		private ElectionEventContextPayload electionEventContextPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(electionEventId));
			final PathResolver pathResolver = new PathResolver(tempDir.toString(), Path.of(""));

			electionEventContextPayloadFileRepositoryTemp = new ElectionEventContextPayloadFileRepository(objectMapper, pathResolver);
		}

		@BeforeEach
		void setUp() {
			electionEventContextPayload = genElectionEventContextPayload(electionEventId);
		}

		@Test
		@DisplayName("valid election event context payload creates file")
		void save() {
			final Path savedPath = electionEventContextPayloadFileRepositoryTemp.save(electionEventContextPayload);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null election event context payload throws NullPointerException")
		void saveNullElectionEventContext() {
			assertThrows(NullPointerException.class, () -> electionEventContextPayloadFileRepositoryTemp.save(null));
		}

		@Test
		@DisplayName("invalid path throws UncheckedIOException")
		void invalidPath() {
			final PathResolver pathResolver = new PathResolver("invalidPath", Path.of(""));
			final ElectionEventContextPayloadFileRepository repository = new ElectionEventContextPayloadFileRepository(
					DomainObjectMapper.getNewInstance(), pathResolver);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> repository.save(electionEventContextPayload));

			final Path electionEventContextPath = pathResolver.resolveElectionEventPath(electionEventId).resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to serialize election event context payload. [electionEventId: %s, path: %s]", electionEventId,
					electionEventContextPath);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

	@Nested
	@DisplayName("calling existsById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistsByIdTest {

		@Test
		@DisplayName("for existing election event context payload returns true")
		void existingElectionEventContext() {
			assertTrue(electionEventContextPayloadFileRepository.existsById(electionEventId));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> electionEventContextPayloadFileRepository.existsById("invalidId"));
		}

		@Test
		@DisplayName("for non existing election event context payload returns false")
		void nonExistingElectionEventContext() {
			final String nonExistingElectionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			assertFalse(electionEventContextPayloadFileRepository.existsById(nonExistingElectionEventId));
		}

	}

	@Nested
	@DisplayName("calling findById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByIdTest {

		@Test
		@DisplayName("for existing election event context payload returns it")
		void existingElectionEventContext() {
			assertTrue(electionEventContextPayloadFileRepository.findById(electionEventId).isPresent());
		}

		@Test
		@DisplayName("for non existing election event context payload return empty optional")
		void nonExistingElectionEventContext() {
			final String nonExistingElectionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			assertFalse(electionEventContextPayloadFileRepository.findById(nonExistingElectionEventId).isPresent());
		}

		@Test
		@DisplayName("for corrupted election event context payload throws NullPointerException")
		void corruptedElectionEventContext() {
			assertThrows(NullPointerException.class, () -> electionEventContextPayloadFileRepository.findById(unsignedElectionEventId));
		}

	}

}
