/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager;

import static ch.post.it.evoting.securedatamanager.commons.Constants.CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.List;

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
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegerOperationsService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.PrimesMappingTable;
import ch.post.it.evoting.domain.configuration.PrimesMappingTableEntry;
import ch.post.it.evoting.domain.configuration.SetupComponentTallyDataPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("A SetupComponentTallyDataPayloadService")
class SetupComponentTallyDataPayloadServiceTest {
	private static final Random random = new RandomService();
	private static final HashService hashService = HashService.getInstance();

	private static final String ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String MISSING_ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String EXISTING_ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String VERIFICATION_CARD_SET_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String INVALID_ID = "invalidId";

	private static ObjectMapper objectMapper;
	private static PathResolver pathResolver;
	private static SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadService;

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");
		objectMapper = DomainObjectMapper.getNewInstance();

		createDirectories(tempDir, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);

		final PathResolver pathResolver = new PathResolver(tempDir.toString());

		final SetupComponentTallyDataPayloadFileRepository setupComponentTallyDataPayloadFileRepository =
				new SetupComponentTallyDataPayloadFileRepository(objectMapper, pathResolver);

		final SetupComponentTallyDataPayload setupComponentTallyDataPayload = validSetupComponentTallyDataPayload(ELECTION_EVENT_ID,
				VERIFICATION_CARD_SET_ID);
		setupComponentTallyDataPayloadFileRepository.save(setupComponentTallyDataPayload);

		setupComponentTallyDataPayloadService = new SetupComponentTallyDataPayloadService(setupComponentTallyDataPayloadFileRepository);
	}

	private static SetupComponentTallyDataPayload validSetupComponentTallyDataPayload(final String electionEventId,
			final String verificationCardSetId) {
		final GqGroup encryptionGroup = SerializationUtils.getGqGroup();
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		final List<String> verificationCardIds = List.of(
				random.genRandomBase16String(32).toLowerCase(),
				random.genRandomBase16String(32).toLowerCase(),
				random.genRandomBase16String(32).toLowerCase());
		final List<ElGamalMultiRecipientPublicKey> verificationCardPublicKeys = List.of(
				SerializationUtils.getPublicKey(),
				SerializationUtils.getPublicKey(),
				SerializationUtils.getPublicKey());
		GqElement encodedVotingOption;
		do {
			encodedVotingOption = gqGroupGenerator.genMember();
		} while (encodedVotingOption.equals(encryptionGroup.getGenerator()) ||
				!BigIntegerOperationsService.isSmallPrime(encodedVotingOption.getValue()));
		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(
				List.of(new PrimesMappingTableEntry("actualVotingOption", encodedVotingOption)));

		final SetupComponentTallyDataPayload setupComponentTallyDataPayload = new SetupComponentTallyDataPayload(electionEventId,
				verificationCardSetId, encryptionGroup, verificationCardIds, verificationCardPublicKeys, primesMappingTable);

		final byte[] payloadHash = hashService.recursiveHash(setupComponentTallyDataPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		setupComponentTallyDataPayload.setSignature(signature);

		return setupComponentTallyDataPayload;
	}

	private static void createDirectories(final Path tempDir, final String electionEventId, final String verificationCardSetId) throws IOException {
		Files.createDirectories(
				tempDir.resolve("sdm/config").resolve(electionEventId).resolve("ONLINE").resolve("voteVerification").resolve(verificationCardSetId));
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private SetupComponentTallyDataPayload setupComponentTallyDataPayload;

		private SetupComponentTallyDataPayloadService setupComponentTallyDataPayloadServiceTemp;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			createDirectories(tempDir, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);

			pathResolver = new PathResolver(tempDir.toString());

			final SetupComponentTallyDataPayloadFileRepository setupComponentTallyDataPayloadFileRepositoryTemp =
					new SetupComponentTallyDataPayloadFileRepository(objectMapper, pathResolver);

			setupComponentTallyDataPayloadServiceTemp = new SetupComponentTallyDataPayloadService(setupComponentTallyDataPayloadFileRepositoryTemp);
		}

		@BeforeEach
		void setUp() {
			setupComponentTallyDataPayload = validSetupComponentTallyDataPayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);
		}

		@Test
		@DisplayName("a valid payload does not throw")
		void saveValidPayload() {
			assertDoesNotThrow(() -> setupComponentTallyDataPayloadServiceTemp.save(setupComponentTallyDataPayload));

			assertTrue(Files.exists(pathResolver.resolveVerificationCardSetPath(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)
					.resolve(CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD)));
		}

		@Test
		@DisplayName("a null setup component tally data payload throws")
		void saveNullPayload() {
			assertThrows(NullPointerException.class, () -> setupComponentTallyDataPayloadServiceTemp.save(null));
		}
	}

	@Nested
	@DisplayName("calling exist")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistTest {

		@Test
		@DisplayName("for valid election event and verification card set returns true")
		void existValidElectionEvent() {
			assertTrue(setupComponentTallyDataPayloadService.exist(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("for null input throws NullPointerException")
		void existNullInput() {
			assertThrows(NullPointerException.class, () -> setupComponentTallyDataPayloadService.exist(null, VERIFICATION_CARD_SET_ID));
			assertThrows(NullPointerException.class, () -> setupComponentTallyDataPayloadService.exist(EXISTING_ELECTION_EVENT_ID, null));
		}

		@Test
		@DisplayName("for invalid input throws FailedValidationException")
		void existInvalidInput() {
			assertThrows(FailedValidationException.class, () -> setupComponentTallyDataPayloadService.exist(INVALID_ID, VERIFICATION_CARD_SET_ID));
			assertThrows(FailedValidationException.class, () -> setupComponentTallyDataPayloadService.exist(EXISTING_ELECTION_EVENT_ID, INVALID_ID));
		}

		@Test
		@DisplayName("for non existing election event returns false")
		void existNonExistingElectionEvent() {
			assertFalse(setupComponentTallyDataPayloadService.exist(MISSING_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

	}

	@Nested
	@DisplayName("loading")
	@TestInstance(TestInstance.Lifecycle.PER_METHOD)
	class LoadTest {

		@Test
		@DisplayName("existing election event and verification card set returns expected setup component tally data payload")
		void loadExistingElectionEventValidSignature() {
			final SetupComponentTallyDataPayload setupComponentTallyDataPayload = setupComponentTallyDataPayloadService.load(ELECTION_EVENT_ID,
					VERIFICATION_CARD_SET_ID);

			assertEquals(ELECTION_EVENT_ID, setupComponentTallyDataPayload.getElectionEventId());
		}

		@Test
		@DisplayName("null input throws NullPointerException")
		void loadNullInput() {
			assertThrows(NullPointerException.class, () -> setupComponentTallyDataPayloadService.load(null, VERIFICATION_CARD_SET_ID));
			assertThrows(NullPointerException.class, () -> setupComponentTallyDataPayloadService.load(ELECTION_EVENT_ID, null));
		}

		@Test
		@DisplayName("invalid input throws FailedValidationException")
		void loadInvalidInput() {
			assertThrows(FailedValidationException.class, () -> setupComponentTallyDataPayloadService.load(INVALID_ID, VERIFICATION_CARD_SET_ID));
			assertThrows(FailedValidationException.class, () -> setupComponentTallyDataPayloadService.load(ELECTION_EVENT_ID, INVALID_ID));
		}

		@Test
		@DisplayName("existing election event and verification card set but with missing payload throws IllegalStateException")
		void loadMissingPayload() {
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> setupComponentTallyDataPayloadService.load(MISSING_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));

			final String errorMessage = String.format(
					"Requested setup component tally data payload is not present. [electionEventId: %s, verificationCardSetId: %s]",
					MISSING_ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

	}

}
