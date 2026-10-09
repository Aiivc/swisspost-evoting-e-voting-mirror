/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.util.Optional;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayloadChunks;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("SetupComponentCMTablePayloadService")
class SetupComponentCMTablePayloadServiceTest {

	private static final String INVALID_ID = "invalidId";
	private static final UUIDGenerator UUID_GENERATOR = UUIDGenerator.getInstance();

	private static SetupComponentCMTablePayloadFileRepository setupComponentCMTablePayloadFileRepository;
	private static SetupComponentCMTablePayloadService setupComponentCMTablePayloadService;

	private String electionEventId;
	private String verificationCardSetId;

	@BeforeAll
	static void setUpAll() {
		setupComponentCMTablePayloadFileRepository = mock(SetupComponentCMTablePayloadFileRepository.class);
		setupComponentCMTablePayloadService = new SetupComponentCMTablePayloadService(setupComponentCMTablePayloadFileRepository);
	}

	private static SetupComponentCMTablePayload generatePayload(final String electionEventId, final String verificationCardSetId,
			final int chunkId) {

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

	@BeforeEach
	void setUp() {
		reset(setupComponentCMTablePayloadFileRepository);
		electionEventId = UUID_GENERATOR.generate();
		verificationCardSetId = UUID_GENERATOR.generate();
	}

	@Nested
	@DisplayName("saving")
	class SaveTest {

		@Test
		@DisplayName("valid chunks saves each payload")
		void validChunks() {
			final int chunkCount = 3;
			final ImmutableList<SetupComponentCMTablePayload> payloads = IntStream.range(0, chunkCount)
					.mapToObj(chunkId -> generatePayload(electionEventId, verificationCardSetId, chunkId))
					.collect(toImmutableList());

			setupComponentCMTablePayloadService.save(new SetupComponentCMTablePayloadChunks(payloads));

			payloads.forEach(payload -> verify(setupComponentCMTablePayloadFileRepository).save(payload));
			verify(setupComponentCMTablePayloadFileRepository, times(chunkCount)).save(any());
		}

		@Test
		@DisplayName("null chunks throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> setupComponentCMTablePayloadService.save(null));
		}

	}

	@Nested
	@DisplayName("loading with")
	class LoadTest {

		@Test
		@DisplayName("existing payload returns it")
		void existingPayload() {
			final int chunkId = 1;
			final SetupComponentCMTablePayload payload = generatePayload(electionEventId, verificationCardSetId, chunkId);
			when(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(electionEventId, verificationCardSetId,
					chunkId)).thenReturn(Optional.of(payload));

			assertEquals(payload, setupComponentCMTablePayloadService.load(electionEventId, verificationCardSetId, chunkId));
		}

		@Test
		@DisplayName("not existing payload throws IllegalStateException")
		void nonExistingPayload() {
			when(setupComponentCMTablePayloadFileRepository.findByElectionEventIdAndVerificationCardSetId(anyString(), anyString(), anyInt()))
					.thenReturn(Optional.empty());

			assertThrows(IllegalStateException.class, () -> setupComponentCMTablePayloadService.load(electionEventId, verificationCardSetId, 0));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrows(NullPointerException.class, () -> setupComponentCMTablePayloadService.load(null, verificationCardSetId, 0)),
					() -> assertThrows(NullPointerException.class, () -> setupComponentCMTablePayloadService.load(electionEventId, null, 0))
			);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadService.load(INVALID_ID, verificationCardSetId, 0)),
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadService.load(electionEventId, INVALID_ID, 0))
			);
		}

		@ParameterizedTest(name = "negative chunk id {0} throws IllegalArgumentException")
		@ValueSource(ints = { -1, Integer.MIN_VALUE })
		void negativeChunkId(final int chunkId) {
			assertThrows(IllegalArgumentException.class,
					() -> setupComponentCMTablePayloadService.load(electionEventId, verificationCardSetId, chunkId));

			verifyNoInteractions(setupComponentCMTablePayloadFileRepository);
		}

	}

	@Nested
	@DisplayName("getting the chunk count with")
	class GetChunkCountTest {

		@Test
		@DisplayName("valid ids returns the repository count")
		void validIds() {
			final int chunkCount = 5;
			when(setupComponentCMTablePayloadFileRepository.count(electionEventId, verificationCardSetId)).thenReturn(chunkCount);

			assertEquals(chunkCount, setupComponentCMTablePayloadService.getChunkCount(electionEventId, verificationCardSetId));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadService.getChunkCount(null, verificationCardSetId)),
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadService.getChunkCount(electionEventId, null))
			);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadService.getChunkCount(INVALID_ID, verificationCardSetId)),
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadService.getChunkCount(electionEventId, INVALID_ID))
			);
		}

	}

	@Nested
	@DisplayName("getting the payload size with")
	class GetPayloadSizeTest {

		@Test
		@DisplayName("valid ids returns the repository payload size")
		void validIds() {
			final long payloadSize = 1024L;
			when(setupComponentCMTablePayloadFileRepository.getPayloadSize(electionEventId, verificationCardSetId)).thenReturn(payloadSize);

			assertEquals(payloadSize, setupComponentCMTablePayloadService.getPayloadSize(electionEventId, verificationCardSetId));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadService.getPayloadSize(null, verificationCardSetId)),
					() -> assertThrows(NullPointerException.class,
							() -> setupComponentCMTablePayloadService.getPayloadSize(electionEventId, null))
			);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadService.getPayloadSize(INVALID_ID, verificationCardSetId)),
					() -> assertThrows(FailedValidationException.class,
							() -> setupComponentCMTablePayloadService.getPayloadSize(electionEventId, INVALID_ID))
			);
		}

	}

}
