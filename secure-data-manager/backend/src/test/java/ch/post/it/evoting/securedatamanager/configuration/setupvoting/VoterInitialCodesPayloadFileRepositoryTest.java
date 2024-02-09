/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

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
import ch.post.it.evoting.domain.configuration.setupvoting.VoterInitialCodes;
import ch.post.it.evoting.domain.configuration.setupvoting.VoterInitialCodesPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.Alphabet;
import ch.post.it.evoting.evotinglibraries.domain.common.StartVotingKeyAlphabet;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting.GenRandomSVKAlgorithm;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@DisplayName("A VoterInitialCodesPayloadFileRepository")
class VoterInitialCodesPayloadFileRepositoryTest {
	private static final Random random = RandomFactory.createRandom();

	private static final String NON_EXISTING_ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);
	private static final String EXISTING_ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);
	private static final String EXISTING_VOTING_CARD_SET_ID = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);
	private static final int NUMBER_OF_VOTER_INITIAL_CODES = 3;

	private static ObjectMapper objectMapper;
	private static VoterInitialCodesPayloadFileRepository voterInitialCodesPayloadFileRepository;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		objectMapper = DomainObjectMapper.getNewInstance();

		createDirectories(tempDir);

		final PathResolver pathResolver = new PathResolver(tempDir.toString());

		voterInitialCodesPayloadFileRepository = new VoterInitialCodesPayloadFileRepository(objectMapper, pathResolver);

		final VoterInitialCodesPayloadFileRepository repository = new VoterInitialCodesPayloadFileRepository(objectMapper, pathResolver);

		repository.save(validVoterInitialCodesPayload(), EXISTING_VOTING_CARD_SET_ID);
	}

	private static VoterInitialCodesPayload validVoterInitialCodesPayload() {
		final List<String> voterIdentifications = random.genUniqueDecimalStrings(8, NUMBER_OF_VOTER_INITIAL_CODES);
		final List<String> UUIDs = List.of(
				random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
				random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH),
				random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH));
		final GenRandomSVKAlgorithm genRandomSVKAlgorithm = new GenRandomSVKAlgorithm(random);
		final StartVotingKeyAlphabet A_SVK = StartVotingKeyAlphabet.getInstance();
		final List<String> SVKs = List.of(
				genRandomSVKAlgorithm.genRandomSVK(Constants.SVK_LENGTH, A_SVK),
				genRandomSVKAlgorithm.genRandomSVK(Constants.SVK_LENGTH, A_SVK),
				genRandomSVKAlgorithm.genRandomSVK(Constants.SVK_LENGTH, A_SVK));
		final List<String> extendedAuthenticationFactor = random.genUniqueDecimalStrings(8, NUMBER_OF_VOTER_INITIAL_CODES);
		final List<String> BCKs = random.genUniqueDecimalStrings(9, NUMBER_OF_VOTER_INITIAL_CODES);

		final List<VoterInitialCodes> voterInitialCodes = IntStream.range(0, NUMBER_OF_VOTER_INITIAL_CODES).mapToObj(i -> new VoterInitialCodes(
				voterIdentifications.get(i), UUIDs.get(i), UUIDs.get(i), SVKs.get(i), extendedAuthenticationFactor.get(i), BCKs.get(i))
		).toList();

		return new VoterInitialCodesPayload(EXISTING_ELECTION_EVENT_ID, EXISTING_VOTING_CARD_SET_ID, voterInitialCodes);
	}

	private static void createDirectories(final Path tempDir) throws IOException {
		Files.createDirectories(
				tempDir.resolve("sdm/config")
						.resolve(VoterInitialCodesPayloadFileRepositoryTest.EXISTING_ELECTION_EVENT_ID)
						.resolve("ONLINE")
						.resolve("printing"));
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private VoterInitialCodesPayloadFileRepository voterInitialCodesPayloadFileRepositoryTemp;
		private VoterInitialCodesPayload voterInitialCodesPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			createDirectories(tempDir);

			final PathResolver pathResolver = new PathResolver(tempDir.toString());
			voterInitialCodesPayloadFileRepositoryTemp = new VoterInitialCodesPayloadFileRepository(objectMapper, pathResolver);
		}

		@BeforeEach
		void setUp() {
			voterInitialCodesPayload = validVoterInitialCodesPayload();
		}

		@Test
		@DisplayName("valid voter initial codes payload creates file")
		void save() {
			final Path savedPath = voterInitialCodesPayloadFileRepositoryTemp.save(voterInitialCodesPayload, EXISTING_VOTING_CARD_SET_ID);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void saveNullVoterInitialCodes() {
			assertThrows(NullPointerException.class, () -> voterInitialCodesPayloadFileRepositoryTemp.save(null, EXISTING_VOTING_CARD_SET_ID));
			assertThrows(NullPointerException.class, () -> voterInitialCodesPayloadFileRepositoryTemp.save(voterInitialCodesPayload, null));
		}
	}

	@Nested
	@DisplayName("calling findByElectionEventIdAndVotingCardSetId")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByIdTest {

		@Test
		@DisplayName("for existing voter initial codes payload returns it")
		void existingVoterInitialCodes() {
			assertTrue(voterInitialCodesPayloadFileRepository.findByElectionEventIdAndVotingCardSetId(EXISTING_ELECTION_EVENT_ID,
					EXISTING_VOTING_CARD_SET_ID).isPresent());
		}

		@Test
		@DisplayName("for non existing voter initial codes payload return empty optional")
		void nonExistingVoterInitialCodes() {
			assertFalse(voterInitialCodesPayloadFileRepository.findByElectionEventIdAndVotingCardSetId(NON_EXISTING_ELECTION_EVENT_ID,
					EXISTING_VOTING_CARD_SET_ID).isPresent());
		}

	}

}
