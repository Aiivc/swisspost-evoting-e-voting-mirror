/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.securedatamanager.commons.Constants.CONFIG_DIR_NAME_ONLINE;
import static ch.post.it.evoting.securedatamanager.commons.Constants.CONFIG_DIR_NAME_VOTEVERIFICATION;
import static ch.post.it.evoting.securedatamanager.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayloadFileRepository.PAYLOAD_FILE_NAME;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@DisplayName("A LongVoteCastReturnCodesAllowListPayloadFileRepository")
class LongVoteCastReturnCodesAllowListPayloadFileRepositoryTest {

	private static final CryptoPrimitives cryptoPrimitives = CryptoPrimitivesService.get();
	private static final String ELECTION_EVENT_ID = cryptoPrimitives.genRandomBase16String(32).toLowerCase();
	private static final String VERIFICATION_CARD_SET_ID = cryptoPrimitives.genRandomBase16String(32).toLowerCase();
	private static final String CORRUPTED_VERIFICATION_CARD_SET_ID = cryptoPrimitives.genRandomBase16String(32).toLowerCase();
	private static final String NON_EXISTING_VERIFICATION_CARD_SET_ID = cryptoPrimitives.genRandomBase16String(32).toLowerCase();

	private static final HashService hashService = HashService.getInstance();

	private static PathResolver pathResolver;
	private static ObjectMapper objectMapper;
	private static LongVoteCastReturnCodesAllowListPayloadFileRepository longVoteCastReturnCodesAllowListPayloadFileRepository;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {
		objectMapper = DomainObjectMapper.getNewInstance();

		Files.createDirectories(
				tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve(CONFIG_DIR_NAME_ONLINE).resolve(CONFIG_DIR_NAME_VOTEVERIFICATION)
						.resolve(VERIFICATION_CARD_SET_ID));
		Files.createDirectories(
				tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve(CONFIG_DIR_NAME_ONLINE).resolve(CONFIG_DIR_NAME_VOTEVERIFICATION)
						.resolve(CORRUPTED_VERIFICATION_CARD_SET_ID));

		pathResolver = new PathResolver(tempDir.toString());

		longVoteCastReturnCodesAllowListPayloadFileRepository = new LongVoteCastReturnCodesAllowListPayloadFileRepository(objectMapper, pathResolver);

		final LongVoteCastReturnCodesAllowListPayloadFileRepository repository =
				new LongVoteCastReturnCodesAllowListPayloadFileRepository(objectMapper, pathResolver);

		repository.save(validLongVoteCastReturnCodesAllowListPayload());
		repository.save(unsignedLongVoteCastReturnCodesAllowListPayload());
	}

	private static LongVoteCastReturnCodesAllowListPayload validLongVoteCastReturnCodesAllowListPayload() {
		final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload =
				new LongVoteCastReturnCodesAllowListPayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, Arrays.asList("A", "B", "C"));

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();

		longVoteCastReturnCodesAllowListPayload.setSignature(
				new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate }));

		return longVoteCastReturnCodesAllowListPayload;
	}

	private static LongVoteCastReturnCodesAllowListPayload unsignedLongVoteCastReturnCodesAllowListPayload() {
		return new LongVoteCastReturnCodesAllowListPayload(ELECTION_EVENT_ID, CORRUPTED_VERIFICATION_CARD_SET_ID, Arrays.asList("A", "B", "C"));
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private LongVoteCastReturnCodesAllowListPayloadFileRepository longVoteCastReturnCodesAllowListPayloadFileRepositoryTemp;

		private LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(
					tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve(CONFIG_DIR_NAME_ONLINE).resolve(CONFIG_DIR_NAME_VOTEVERIFICATION)
							.resolve(VERIFICATION_CARD_SET_ID));

			final PathResolver pathResolver = new PathResolver(tempDir.toString());
			longVoteCastReturnCodesAllowListPayloadFileRepositoryTemp = new LongVoteCastReturnCodesAllowListPayloadFileRepository(objectMapper,
					pathResolver);
		}

		@BeforeEach
		void setUp() {
			longVoteCastReturnCodesAllowListPayload = validLongVoteCastReturnCodesAllowListPayload();
		}

		@Test
		@DisplayName("valid vote cast return codes allow list payload creates file")
		void save() {
			final Path savedPath = longVoteCastReturnCodesAllowListPayloadFileRepositoryTemp.save(longVoteCastReturnCodesAllowListPayload);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null vote cast return codes allow list payload throws NullPointerException")
		void saveNullLongVoteCastReturnCodesAllowList() {
			assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListPayloadFileRepositoryTemp.save(null));
		}

		@Test
		@DisplayName("invalid path throws UncheckedIOException")
		void invalidPath() {
			final PathResolver pathResolver = new PathResolver("invalidPath");
			final LongVoteCastReturnCodesAllowListPayloadFileRepository repository = new LongVoteCastReturnCodesAllowListPayloadFileRepository(
					DomainObjectMapper.getNewInstance(),
					pathResolver);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> repository.save(
					longVoteCastReturnCodesAllowListPayload));

			final Path longVoteCastReturnCodesAllowListPath = pathResolver.resolveVerificationCardSetPath(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID)
					.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to serialize vote cast return codes allow list payload. [electionEventId: %s, path: %s]", ELECTION_EVENT_ID,
					longVoteCastReturnCodesAllowListPath);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

	@Nested
	@DisplayName("calling existsByElectionEventIdAndVerificationCardSetId")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistsByElectionEventIdAndVerificationCardSetIdTest {

		@Test
		@DisplayName("for existing vote cast return codes allow list payload returns true")
		void existingLongVoteCastReturnCodesAllowList() {
			assertTrue(longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
					VERIFICATION_CARD_SET_ID));
		}

		@Test
		@DisplayName("with invalid id throws an exception")
		void invalidIdThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(
									null, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(
									"invalidElectionEventId", VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(
									ELECTION_EVENT_ID, null)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(
									ELECTION_EVENT_ID, "invalidVerificationCardSetId")));
		}

		@Test
		@DisplayName("for non existing vote cast return codes allow list payload returns false")
		void nonExistingLongVoteCastReturnCodesAllowList() {
			assertFalse(longVoteCastReturnCodesAllowListPayloadFileRepository.existsByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
					NON_EXISTING_VERIFICATION_CARD_SET_ID));
		}

	}

	@Nested
	@DisplayName("calling findByElectionEventIdAndVerificationCardSetId")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByElectionEventIdAndVerificationCardSetIdTest {

		@Test
		@DisplayName("for existing vote cast return codes allow list payload returns it")
		void existingLongVoteCastReturnCodesAllowList() {
			assertTrue(longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
					VERIFICATION_CARD_SET_ID).isPresent());
		}

		@Test
		@DisplayName("for non existing vote cast return codes allow list payload return empty optional")
		void nonExistingLongVoteCastReturnCodesAllowList() {
			assertFalse(longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
							NON_EXISTING_VERIFICATION_CARD_SET_ID)
					.isPresent());
		}

		@Test
		@DisplayName("for corrupted vote cast return codes allow list payload throws UncheckedIOException")
		void corruptedLongVoteCastReturnCodesAllowList() {
			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(ELECTION_EVENT_ID,
							CORRUPTED_VERIFICATION_CARD_SET_ID));

			final Path verificationCardSetPath = pathResolver.resolveVerificationCardSetPath(ELECTION_EVENT_ID, CORRUPTED_VERIFICATION_CARD_SET_ID);
			final Path longVoteCastReturnCodesAllowListPath = verificationCardSetPath.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to deserialize vote cast return codes allow list payload. [electionEventId: %s, verificationCardSetId: %s, path: %s]",
					ELECTION_EVENT_ID, CORRUPTED_VERIFICATION_CARD_SET_ID, longVoteCastReturnCodesAllowListPath);

			assertEquals(errorMessage, exception.getMessage());
		}

		@Test
		@DisplayName("with invalid id throws an exception")
		void invalidIdThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(
									null, VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(
									"invalidElectionEventId", VERIFICATION_CARD_SET_ID)),
					() -> assertThrows(NullPointerException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(
									ELECTION_EVENT_ID, null)),
					() -> assertThrows(FailedValidationException.class,
							() -> longVoteCastReturnCodesAllowListPayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(
									ELECTION_EVENT_ID, "invalidVerificationCardSetId")));
		}

	}

}
