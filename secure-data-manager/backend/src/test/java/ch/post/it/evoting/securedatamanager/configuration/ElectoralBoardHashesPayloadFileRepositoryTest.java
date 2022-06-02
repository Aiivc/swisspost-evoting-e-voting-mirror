/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.securedatamanager.configuration.ElectoralBoardHashesPayloadFileRepository.PAYLOAD_FILE_NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.ElectoralBoardHashesPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@DisplayName("An ElectoralBoardHashesPayloadFileRepository")
class ElectoralBoardHashesPayloadFileRepositoryTest {

	private static final String NON_EXISTING_ELECTION_EVENT_ID = "414bd34dcf6e4de4b771a92fa3849d3d";
	private static final String EXISTING_ELECTION_EVENT_ID = "df384f4747a0819718c22cc57ed8183d";
	private static final String CORRUPTED_ELECTION_EVENT_ID = "514bd34dcf6e4de4b771a92fa3849d3d";
	private static final ImmutableList<byte[]> ELECTORAL_BOARD_HASHES = ImmutableList.of("Password_EB1_2".getBytes(StandardCharsets.UTF_8),
			"Password_EB2_2".getBytes(StandardCharsets.UTF_8));

	private static PathResolver pathResolver;
	private static ObjectMapper objectMapper;
	private static ElectoralBoardHashesPayloadFileRepository electoralBoardHashesPayloadFileRepository;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		objectMapper = DomainObjectMapper.getNewInstance();

		Files.createDirectories(tempDir.resolve("sdm/config").resolve(EXISTING_ELECTION_EVENT_ID).resolve("OFFLINE"));
		Files.createDirectories(tempDir.resolve("sdm/config").resolve(CORRUPTED_ELECTION_EVENT_ID).resolve("OFFLINE"));

		pathResolver = new PathResolver(tempDir.toString());

		electoralBoardHashesPayloadFileRepository = new ElectoralBoardHashesPayloadFileRepository(objectMapper, pathResolver);

		final ElectoralBoardHashesPayloadFileRepository repository = new ElectoralBoardHashesPayloadFileRepository(objectMapper, pathResolver);

		repository.save(validElectoralBoardHashesPayload());
		repository.save(unsignedElectoralBoardHashesPayload());
	}

	private static ElectoralBoardHashesPayload validElectoralBoardHashesPayload() {
		final ElectoralBoardHashesPayload electoralBoardHashesPayload =
				new ElectoralBoardHashesPayload(EXISTING_ELECTION_EVENT_ID, ELECTORAL_BOARD_HASHES);

		final byte[] signature = new byte[] { 1, 2 };
		final CryptoPrimitivesPayloadSignature electoralBoardHashesPayloadSignature = new CryptoPrimitivesPayloadSignature(signature, null);
		electoralBoardHashesPayload.setSignature(electoralBoardHashesPayloadSignature);

		return electoralBoardHashesPayload;
	}

	private static ElectoralBoardHashesPayload unsignedElectoralBoardHashesPayload() {
		return new ElectoralBoardHashesPayload(CORRUPTED_ELECTION_EVENT_ID, ELECTORAL_BOARD_HASHES);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private ElectoralBoardHashesPayloadFileRepository electoralBoardHashesPayloadFileRepositoryTemp;

		private ElectoralBoardHashesPayload electoralBoardHashesPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(EXISTING_ELECTION_EVENT_ID).resolve("OFFLINE"));

			final PathResolver pathResolver = new PathResolver(tempDir.toString());
			electoralBoardHashesPayloadFileRepositoryTemp = new ElectoralBoardHashesPayloadFileRepository(objectMapper, pathResolver);
		}

		@BeforeEach
		void setUp() {
			electoralBoardHashesPayload = getValidElectoralBoardHashesPayload();
		}

		@Test
		@DisplayName("valid electoral board hashes payload creates file")
		void save() {
			final Path savedPath = electoralBoardHashesPayloadFileRepositoryTemp.save(electoralBoardHashesPayload);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null electoral board hashes payload throws NullPointerException")
		void saveNullElectionEventContext() {
			assertThrows(NullPointerException.class, () -> electoralBoardHashesPayloadFileRepositoryTemp.save(null));
		}

		@Test
		@DisplayName("invalid path throws UncheckedIOException")
		void invalidPath() {
			final PathResolver pathResolver = new PathResolver("invalidPath");
			final ElectoralBoardHashesPayloadFileRepository repository =
					new ElectoralBoardHashesPayloadFileRepository(DomainObjectMapper.getNewInstance(), pathResolver);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> repository.save(electoralBoardHashesPayload));

			final Path electionEventContextPath = pathResolver.resolveElectionEventPath(EXISTING_ELECTION_EVENT_ID).resolve("OFFLINE")
					.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to serialize electoral board hashes payload. [electionEventId: %s, path: %s]", EXISTING_ELECTION_EVENT_ID,
					electionEventContextPath);

			assertEquals(errorMessage, exception.getMessage());
		}

		private ElectoralBoardHashesPayload getValidElectoralBoardHashesPayload() {
			final ElectoralBoardHashesPayload electoralBoardHashesPayload =
					new ElectoralBoardHashesPayload(EXISTING_ELECTION_EVENT_ID, ELECTORAL_BOARD_HASHES);

			final byte[] payloadHash = HashService.getInstance().recursiveHash(electoralBoardHashesPayload);
			final X509Certificate certificate = SerializationUtils.generateTestCertificate();
			final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(payloadHash,
					new X509Certificate[] { certificate });
			electoralBoardHashesPayload.setSignature(signature);

			return electoralBoardHashesPayload;
		}
	}

	@Nested
	@DisplayName("calling existsById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistsByIdTest {

		@Test
		@DisplayName("for existing electoral board hashes payload returns true")
		void existingElectionEventContext() {
			assertTrue(electoralBoardHashesPayloadFileRepository.existsById(EXISTING_ELECTION_EVENT_ID));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> electoralBoardHashesPayloadFileRepository.existsById("invalidId"));
		}

		@Test
		@DisplayName("for non existing electoral board hashes payload returns false")
		void nonExistingElectionEventContext() {
			assertFalse(electoralBoardHashesPayloadFileRepository.existsById(NON_EXISTING_ELECTION_EVENT_ID));
		}

	}

	@Nested
	@DisplayName("calling findById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByIdTest {

		@Test
		@DisplayName("for existing electoral board hashes payload returns it")
		void existingElectionEventContext() {
			assertTrue(electoralBoardHashesPayloadFileRepository.findById(EXISTING_ELECTION_EVENT_ID).isPresent());
		}

		@Test
		@DisplayName("for non existing electoral board hashes payload return empty optional")
		void nonExistingElectionEventContext() {
			assertFalse(electoralBoardHashesPayloadFileRepository.findById(NON_EXISTING_ELECTION_EVENT_ID).isPresent());
		}

		@Test
		@DisplayName("for corrupted electoral board hashes payload throws UncheckedIOException")
		void corruptedElectionEventContext() {
			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> electoralBoardHashesPayloadFileRepository.findById(CORRUPTED_ELECTION_EVENT_ID));

			final Path electionEventPath = pathResolver.resolveElectionEventPath(CORRUPTED_ELECTION_EVENT_ID).resolve("OFFLINE");
			final Path electionEventContextPath = electionEventPath.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format("Failed to deserialize electoral board hashes payload. [electionEventId: %s, path: %s]",
					CORRUPTED_ELECTION_EVENT_ID, electionEventContextPath);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

}
