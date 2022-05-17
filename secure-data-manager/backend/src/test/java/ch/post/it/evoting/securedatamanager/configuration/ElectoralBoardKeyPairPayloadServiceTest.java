/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SignatureException;
import java.util.Objects;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.ElectoralBoardKeyPairPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("An ElectoralBoardKeyPairPayloadService")
class ElectoralBoardKeyPairPayloadServiceTest {

	private static final String ELECTION_EVENT_ID = "df384f4747a0819718c22cc57ed8183d";
	private static final String MISSING_ELECTION_EVENT_ID = "414bd34dcf6e4de4b771a92fa3849d3d";
	private static final String INVALID_SIGNATURE_ELECTION_EVENT_ID = "b771a92fa3849d3d414bd34dcf6e4de4";
	private static final String INVALID_ID = "invalidId";

	private static final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmConfigMock = mock(SignatureKeystoreService.class);
	private static final SignatureKeystoreService<Alias> signatureKeystoreServiceSdmTallyMock = mock(SignatureKeystoreService.class);

	private static ObjectMapper objectMapper;
	private static PathResolver pathResolver;
	private static ElectoralBoardKeyPairPayloadService electoralBoardKeyPairPayloadService;
	private static ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload;

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@BeforeAll
	static void setUpAll() throws URISyntaxException, SignatureException {

		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		objectMapper = DomainObjectMapper.getNewInstance();
		final Path path = Paths.get(
				Objects.requireNonNull(ElectoralBoardKeyPairPayloadServiceTest.class.getResource("/ElectoralBoardKeyPairPayloadServiceTest/"))
						.toURI());
		final PathResolver pathResolver = new PathResolver(path.toString());

		final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository =
				new ElectoralBoardKeyPairPayloadFileRepository(objectMapper, pathResolver);

		assert (electoralBoardKeyPairPayloadFileRepository.findById(ELECTION_EVENT_ID).isPresent());
		electoralBoardKeyPairPayload = electoralBoardKeyPairPayloadFileRepository.findById(ELECTION_EVENT_ID).get();
		final byte[] savedPayloadSignature = electoralBoardKeyPairPayload.getSignature().getSignatureContents();
		when(signatureKeystoreServiceSdmConfigMock.generateSignature(any(), any())).thenReturn(savedPayloadSignature);

		electoralBoardKeyPairPayloadService = new ElectoralBoardKeyPairPayloadService(electoralBoardKeyPairPayloadFileRepository,
				signatureKeystoreServiceSdmConfigMock, signatureKeystoreServiceSdmTallyMock);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private ElGamalMultiRecipientKeyPair electoralBoarKeyPair;

		private ElectoralBoardKeyPairPayloadService electoralBoardKeyPairPayloadServiceTemp;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve("OFFLINE"));

			pathResolver = new PathResolver(tempDir.toString());
			final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepositoryTemp = new ElectoralBoardKeyPairPayloadFileRepository(
					objectMapper, pathResolver);

			electoralBoardKeyPairPayloadServiceTemp = new ElectoralBoardKeyPairPayloadService(electoralBoardKeyPairPayloadFileRepositoryTemp,
					signatureKeystoreServiceSdmConfigMock, signatureKeystoreServiceSdmTallyMock);
		}

		@BeforeEach
		void setUp() {
			final ElGamalMultiRecipientPrivateKey electoralBoardPrivateKey = SerializationUtils.getPrivateKey();
			final GqElement generator = SerializationUtils.getGqGroup().getGenerator();
			electoralBoarKeyPair = ElGamalMultiRecipientKeyPair.from(electoralBoardPrivateKey, generator);
		}

		@Test
		@DisplayName("a valid payload does not throw")
		void saveValidPayload() throws SignatureException {
			assertDoesNotThrow(() -> electoralBoardKeyPairPayloadServiceTemp.save(ELECTION_EVENT_ID, electoralBoarKeyPair));

			// only the SDM Config should save the electoral board key pair
			verify(signatureKeystoreServiceSdmConfigMock, atLeast(1)).generateSignature(any(), any());
			verify(signatureKeystoreServiceSdmTallyMock, times(0)).generateSignature(any(), any());

			assertTrue(Files.exists(
					pathResolver.resolveOfflinePath(ELECTION_EVENT_ID).resolve(ElectoralBoardKeyPairPayloadFileRepository.PAYLOAD_FILE_NAME)));
		}

		@Test
		@DisplayName("invalid signature throws IllegalStateException and does not save")
		void saveInvalidSignature() throws SignatureException {
			when(signatureKeystoreServiceSdmConfigMock.generateSignature(any(), any())).thenThrow(SignatureException.class);
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electoralBoardKeyPairPayloadServiceTemp.save(INVALID_SIGNATURE_ELECTION_EVENT_ID, electoralBoarKeyPair));

			// only the SDM Config should save the electoral board key pair
			verify(signatureKeystoreServiceSdmConfigMock, atLeast(1)).generateSignature(any(), any());
			verify(signatureKeystoreServiceSdmTallyMock, times(0)).generateSignature(any(), any());


			final String errorMessage = String.format("Could not sign electoral board key pair payload. [electionEventId: %s]",
					INVALID_SIGNATURE_ELECTION_EVENT_ID);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());

			assertTrue(Files.notExists(pathResolver.resolveOfflinePath(INVALID_SIGNATURE_ELECTION_EVENT_ID)
					.resolve(ElectoralBoardKeyPairPayloadFileRepository.PAYLOAD_FILE_NAME)));
		}

		@Test
		@DisplayName("a invalid election event id or electoral board key pair throws")
		void saveNullPayload() {
			assertThrows(NullPointerException.class, () -> electoralBoardKeyPairPayloadServiceTemp.save(null, electoralBoarKeyPair));
			assertThrows(NullPointerException.class, () -> electoralBoardKeyPairPayloadServiceTemp.save(ELECTION_EVENT_ID, null));
			assertThrows(FailedValidationException.class, () -> electoralBoardKeyPairPayloadServiceTemp.save(INVALID_ID, electoralBoarKeyPair));
		}
	}

	@Nested
	@DisplayName("calling exist")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistTest {

		@Test
		@DisplayName("for valid election event returns true")
		void existValidElectionEvent() {
			assertTrue(electoralBoardKeyPairPayloadService.exist(ELECTION_EVENT_ID));
		}

		@Test
		@DisplayName("for invalid election event id throws FailedValidationException")
		void existInvalidElectionEvent() {
			assertThrows(FailedValidationException.class, () -> electoralBoardKeyPairPayloadService.exist(INVALID_ID));
		}

		@Test
		@DisplayName("for non existing election event returns false")
		void existNonExistingElectionEvent() {
			assertFalse(electoralBoardKeyPairPayloadService.exist(MISSING_ELECTION_EVENT_ID));
		}

	}

	@Nested
	@DisplayName("loading")
	@TestInstance(TestInstance.Lifecycle.PER_METHOD)
	class LoadTest {

		@Test
		@DisplayName("existing election event with valid signature returns expected electoral board key pair")
		void loadExistingElectionEventValidSignature() throws SignatureException {
			when(signatureKeystoreServiceSdmTallyMock.verifySignature(any(), any(), any(), any())).thenReturn(true);
			final ElGamalMultiRecipientKeyPair electoralBoardKeyPair = electoralBoardKeyPairPayloadService.load(ELECTION_EVENT_ID);

			// only the SDM Tally should load the electoral board key pair
			verify(signatureKeystoreServiceSdmTallyMock, atLeast(1)).verifySignature(any(), any(), any(), any());
			verify(signatureKeystoreServiceSdmConfigMock, times(0)).verifySignature(any(), any(), any(), any());

			assertNotNull(electoralBoardKeyPair);
			assertEquals(electoralBoardKeyPairPayload.getElectoralBoardKeyPair(), electoralBoardKeyPair);
		}

		@Test
		@DisplayName("invalidate signature throws IllegalStateException and does not load")
		void loadInvalidSignatureThrows() throws SignatureException {
			when(signatureKeystoreServiceSdmTallyMock.verifySignature(any(), any(), any(), any())).thenReturn(false);
			final InvalidPayloadSignatureException exception = assertThrows(InvalidPayloadSignatureException.class,
					() -> electoralBoardKeyPairPayloadService.load(ELECTION_EVENT_ID));

			// only the SDM Tally should load the electoral board key pair
			verify(signatureKeystoreServiceSdmTallyMock, atLeast(1)).verifySignature(any(), any(), any(), any());
			verify(signatureKeystoreServiceSdmConfigMock, times(0)).verifySignature(any(), any(), any(), any());

			final String errorMessage = String.format("Signature of payload %s is invalid. [electionEventId: %s]",
					ElectoralBoardKeyPairPayload.class.getSimpleName(), ELECTION_EVENT_ID);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("invalid election event id throws FailedValidationException")
		void loadInvalidElectionEventId() {
			assertThrows(NullPointerException.class, () -> electoralBoardKeyPairPayloadService.load(null));
			assertThrows(FailedValidationException.class, () -> electoralBoardKeyPairPayloadService.load(INVALID_ID));
		}

		@Test
		@DisplayName("existing election event with missing payload throws IllegalStateException")
		void loadMissingPayload() {
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electoralBoardKeyPairPayloadService.load(MISSING_ELECTION_EVENT_ID));

			final String errorMessage = String.format("Requested electoral board key pair payload is not present. [electionEventId: %s]",
					MISSING_ELECTION_EVENT_ID);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

	}

}
