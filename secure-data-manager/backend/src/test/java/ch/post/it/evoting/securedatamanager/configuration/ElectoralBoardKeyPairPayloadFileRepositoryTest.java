/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.securedatamanager.configuration.ElectoralBoardKeyPairPayloadFileRepository.PAYLOAD_FILE_NAME;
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
import java.security.cert.X509Certificate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.ElectoralBoardKeyPairPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("An ElectoralBoardKeyPairPayloadFileRepository")
class ElectoralBoardKeyPairPayloadFileRepositoryTest {

	private static final String NON_EXISTING_ELECTION_EVENT_ID = "414bd34dcf6e4de4b771a92fa3849d3d";
	private static final String EXISTING_ELECTION_EVENT_ID = "df384f4747a0819718c22cc57ed8183d";
	private static final String CORRUPTED_ELECTION_EVENT_ID = "514bd34dcf6e4de4b771a92fa3849d3d";

	private static PathResolver pathResolver;
	private static ObjectMapper objectMapper;
	private static ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository;

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@BeforeAll
	static void setUpAll() throws URISyntaxException {

		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		objectMapper = DomainObjectMapper.getNewInstance();

		final Path path = Paths.get(
				ElectoralBoardKeyPairPayloadFileRepositoryTest.class.getClassLoader().getResource("ElectoralBoardKeyPairPayloadFileRepositoryTest/")
						.toURI());
		pathResolver = new PathResolver(path.toString());
		electoralBoardKeyPairPayloadFileRepository = new ElectoralBoardKeyPairPayloadFileRepository(objectMapper, pathResolver);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepositoryTemp;

		private ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(EXISTING_ELECTION_EVENT_ID).resolve("OFFLINE"));

			final PathResolver pathResolver = new PathResolver(tempDir.toString());
			electoralBoardKeyPairPayloadFileRepositoryTemp = new ElectoralBoardKeyPairPayloadFileRepository(objectMapper, pathResolver);
		}

		@BeforeEach
		void setUp() {
			electoralBoardKeyPairPayload = getValidElectoralBoardKeyPairPayload();
		}

		@Test
		@DisplayName("valid electoral board key pair payload creates file")
		void save() {
			final Path savedPath = electoralBoardKeyPairPayloadFileRepositoryTemp.save(electoralBoardKeyPairPayload);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null electoral board key pair payload throws NullPointerException")
		void saveNullElectionEventContext() {
			assertThrows(NullPointerException.class, () -> electoralBoardKeyPairPayloadFileRepositoryTemp.save(null));
		}

		@Test
		@DisplayName("invalid path throws UncheckedIOException")
		void invalidPath() {
			final PathResolver pathResolver = new PathResolver("invalidPath");
			final ElectoralBoardKeyPairPayloadFileRepository repository =
					new ElectoralBoardKeyPairPayloadFileRepository(DomainObjectMapper.getNewInstance(), pathResolver);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> repository.save(electoralBoardKeyPairPayload));

			final Path electionEventContextPath = pathResolver.resolveElectionEventPath(EXISTING_ELECTION_EVENT_ID).resolve("OFFLINE")
					.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to serialize electoral board key pair payload. [electionEventId: %s, path: %s]", EXISTING_ELECTION_EVENT_ID,
					electionEventContextPath);

			assertEquals(errorMessage, exception.getMessage());
		}

		private ElectoralBoardKeyPairPayload getValidElectoralBoardKeyPairPayload() {
			final GqGroup encryptionGroup = SerializationUtils.getGqGroup();
			final ElGamalMultiRecipientPrivateKey electoralBoardPrivateKey = SerializationUtils.getPrivateKey();
			final GqElement generator = SerializationUtils.getGqGroup().getGenerator();
			final ElGamalMultiRecipientKeyPair electoralBoarKeyPair = ElGamalMultiRecipientKeyPair.from(electoralBoardPrivateKey, generator);

			final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload =
					new ElectoralBoardKeyPairPayload(encryptionGroup, EXISTING_ELECTION_EVENT_ID, electoralBoarKeyPair);

			final byte[] payloadHash = HashService.getInstance().recursiveHash(electoralBoardKeyPairPayload);
			final X509Certificate certificate = SerializationUtils.generateTestCertificate();
			final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(payloadHash,
					new X509Certificate[] { certificate });
			electoralBoardKeyPairPayload.setSignature(signature);

			return electoralBoardKeyPairPayload;
		}

	}

	@Nested
	@DisplayName("calling existsById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistsByIdTest {

		@Test
		@DisplayName("for existing electoral board key pair payload returns true")
		void existingElectionEventContext() {
			assertTrue(electoralBoardKeyPairPayloadFileRepository.existsById(EXISTING_ELECTION_EVENT_ID));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> electoralBoardKeyPairPayloadFileRepository.existsById("invalidId"));
		}

		@Test
		@DisplayName("for non existing electoral board key pair payload returns false")
		void nonExistingElectionEventContext() {
			assertFalse(electoralBoardKeyPairPayloadFileRepository.existsById(NON_EXISTING_ELECTION_EVENT_ID));
		}

	}

	@Nested
	@DisplayName("calling findById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByIdTest {

		@Test
		@DisplayName("for existing electoral board key pair payload returns it")
		void existingElectionEventContext() {
			assertTrue(electoralBoardKeyPairPayloadFileRepository.findById(EXISTING_ELECTION_EVENT_ID).isPresent());
		}

		@Test
		@DisplayName("for non existing electoral board key pair payload return empty optional")
		void nonExistingElectionEventContext() {
			assertFalse(electoralBoardKeyPairPayloadFileRepository.findById(NON_EXISTING_ELECTION_EVENT_ID).isPresent());
		}

		@Test
		@DisplayName("for corrupted electoral board key pair payload throws UncheckedIOException")
		void corruptedElectionEventContext() {
			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> electoralBoardKeyPairPayloadFileRepository.findById(CORRUPTED_ELECTION_EVENT_ID));

			final Path electionEventPath = pathResolver.resolveElectionEventPath(CORRUPTED_ELECTION_EVENT_ID).resolve("OFFLINE");
			final Path electionEventContextPath = electionEventPath.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format("Failed to deserialize electoral board key pair payload. [electionEventId: %s, path: %s]",
					CORRUPTED_ELECTION_EVENT_ID, electionEventContextPath);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

}
