/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.securedatamanager.commons.Constants.CONFIG_DIR_NAME_ONLINE;
import static ch.post.it.evoting.securedatamanager.commons.Constants.CONFIG_DIR_NAME_VOTEVERIFICATION;
import static ch.post.it.evoting.securedatamanager.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayloadFileRepository.PAYLOAD_FILE_NAME;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Collections;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@DisplayName("A LongVoteCastReturnCodesAllowListPayloadService")
class LongVoteCastReturnCodesAllowListPayloadServiceTest {

	private static final Random random = new RandomService();
	private static final String ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String VERIFICATION_CARD_SET_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String NON_EXISTING_VERIFICATION_CARD_SET_ID = random.genRandomBase16String(32).toLowerCase();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();

	private static PathResolver pathResolver;
	private static LongVoteCastReturnCodesAllowListPayloadService longVoteCastReturnCodesAllowListPayloadService;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		Files.createDirectories(
				tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve(CONFIG_DIR_NAME_ONLINE).resolve(CONFIG_DIR_NAME_VOTEVERIFICATION)
						.resolve(VERIFICATION_CARD_SET_ID));

		final PathResolver pathResolver = new PathResolver(tempDir.toString());

		final LongVoteCastReturnCodesAllowListPayloadFileRepository longVoteCastReturnCodesAllowListPayloadFileRepository =
				new LongVoteCastReturnCodesAllowListPayloadFileRepository(objectMapper, pathResolver);

		longVoteCastReturnCodesAllowListPayloadFileRepository.save(validLongVoteCastReturnCodesAllowListPayload());

		longVoteCastReturnCodesAllowListPayloadService = new LongVoteCastReturnCodesAllowListPayloadService(
				longVoteCastReturnCodesAllowListPayloadFileRepository);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private LongVoteCastReturnCodesAllowListPayloadService longVoteCastReturnCodesAllowListPayloadServiceTemp;

		private LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(
					tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve(CONFIG_DIR_NAME_ONLINE).resolve(CONFIG_DIR_NAME_VOTEVERIFICATION)
							.resolve(VERIFICATION_CARD_SET_ID));

			pathResolver = new PathResolver(tempDir.toString());
			final LongVoteCastReturnCodesAllowListPayloadFileRepository longVoteCastReturnCodesAllowListPayloadFileRepositoryTemp =
					new LongVoteCastReturnCodesAllowListPayloadFileRepository(objectMapper, pathResolver);

			longVoteCastReturnCodesAllowListPayloadServiceTemp = new LongVoteCastReturnCodesAllowListPayloadService(
					longVoteCastReturnCodesAllowListPayloadFileRepositoryTemp);
		}

		@BeforeEach
		void setUp() {
			// Create payload.
			longVoteCastReturnCodesAllowListPayload = validLongVoteCastReturnCodesAllowListPayload();
		}

		@Test
		@DisplayName("a valid payload does not throw")
		void saveValidPayload() {
			assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListPayloadServiceTemp.save(longVoteCastReturnCodesAllowListPayload));

			assertTrue(Files.exists(
					pathResolver.resolveVerificationCardSetPath(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID).resolve(PAYLOAD_FILE_NAME)));
		}

		@Test
		@DisplayName("a null payload throws NullPointerException")
		void saveNullPayload() {
			assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListPayloadServiceTemp.save(null));
		}
	}

	@Nested
	@DisplayName("calling exist")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistTest {

		@Test
		@DisplayName("for valid verification card set returns true")
		void existValid() {
			assertTrue(longVoteCastReturnCodesAllowListPayloadService.exist(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("with invalid ids throws an exception")
		void existInvalidIdThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.exist(null, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.exist("invalidElectionEventId", VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.exist(ELECTION_EVENT_ID, null)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.exist(ELECTION_EVENT_ID, "invalidVerificationCardSetId"))
			);
		}

		@Test
		@DisplayName("for non existing verification card set returns false")
		void existNonExistingVerificationCardSet() {
			assertFalse(longVoteCastReturnCodesAllowListPayloadService.exist(ELECTION_EVENT_ID, NON_EXISTING_VERIFICATION_CARD_SET_ID));
		}

	}

	@Nested
	@DisplayName("loading")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class LoadTest {

		@Test
		@DisplayName("existing verification card set returns expected long vote cast return codes allow list payload")
		void loadExistingVerificationCardSet() {

			final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload =
					longVoteCastReturnCodesAllowListPayloadService.load(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);

			assertNotNull(longVoteCastReturnCodesAllowListPayload);
		}

		@Test
		@DisplayName("with invalid ids throws an exception")
		void loadInvalidIdThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.load(null, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.load("invalidElectionEventId", VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.load(ELECTION_EVENT_ID, null)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadService.load(ELECTION_EVENT_ID, "invalidVerificationCardSetId"))
			);
		}

		@Test
		@DisplayName("existing verification card set with missing payload throws")
		void loadMissingPayload() {

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class, () ->
					longVoteCastReturnCodesAllowListPayloadService.load(ELECTION_EVENT_ID, NON_EXISTING_VERIFICATION_CARD_SET_ID));

			assertEquals(String.format(
					"Requested long vote cast return codes allow list payload is not present. [electionEventId: %s, verificationCardSetId: %s]",
					ELECTION_EVENT_ID, NON_EXISTING_VERIFICATION_CARD_SET_ID), Throwables.getRootCause(illegalStateException).getMessage());
		}

	}

	private static LongVoteCastReturnCodesAllowListPayload validLongVoteCastReturnCodesAllowListPayload() {
		final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload =
				new LongVoteCastReturnCodesAllowListPayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, Collections.singletonList("singleElement"));

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();

		longVoteCastReturnCodesAllowListPayload.setSignature(
				new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate }));

		return longVoteCastReturnCodesAllowListPayload;
	}

}
