/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentCMTablePayloadService;

@DisplayName("UploadReturnCodesMappingTableService uploading with")
class UploadReturnCodesMappingTableServiceTest {

	private static final String INVALID_ID = "invalidId";
	private static final long MAX_REQUEST_BODY_SIZE = 25L;
	private static final UUIDGenerator UUID_GENERATOR = UUIDGenerator.getInstance();

	private static SetupComponentCMTablePayloadService setupComponentCMTablePayloadService;
	private static UploadReturnCodesMappingTableRepository uploadReturnCodesMappingTableRepository;

	private String electionEventId;
	private String verificationCardSetId;

	@BeforeAll
	static void setUpAll() {
		setupComponentCMTablePayloadService = mock(SetupComponentCMTablePayloadService.class);
		uploadReturnCodesMappingTableRepository = mock(UploadReturnCodesMappingTableRepository.class);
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
		reset(setupComponentCMTablePayloadService, uploadReturnCodesMappingTableRepository);
		electionEventId = UUID_GENERATOR.generate();
		verificationCardSetId = UUID_GENERATOR.generate();
	}

	private UploadReturnCodesMappingTableService createService(final long maxRequestBodySize) {
		return new UploadReturnCodesMappingTableService(maxRequestBodySize, setupComponentCMTablePayloadService, uploadReturnCodesMappingTableRepository);
	}

	private void mockPayloads(final int chunkCount, final long payloadSize) {
		when(setupComponentCMTablePayloadService.getChunkCount(electionEventId, verificationCardSetId)).thenReturn(chunkCount);
		when(setupComponentCMTablePayloadService.getPayloadSize(electionEventId, verificationCardSetId)).thenReturn(payloadSize);
		when(setupComponentCMTablePayloadService.load(eq(electionEventId), eq(verificationCardSetId), anyInt()))
				.then(invocation -> generatePayload(electionEventId, verificationCardSetId, invocation.getArgument(2)));
	}

	private List<List<Integer>> captureUploadedChunkIds(final int expectedBatchCount) {
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<ImmutableList<SetupComponentCMTablePayload>> captor = ArgumentCaptor.forClass(ImmutableList.class);
		verify(uploadReturnCodesMappingTableRepository, times(expectedBatchCount)).upload(eq(electionEventId), eq(verificationCardSetId),
				captor.capture());

		final List<List<Integer>> uploadedChunkIds = new ArrayList<>();
		captor.getAllValues().forEach(batch -> uploadedChunkIds.add(batch.stream().map(SetupComponentCMTablePayload::getChunkId).toList()));
		uploadedChunkIds.sort(Comparator.comparingInt(List::getFirst));

		return uploadedChunkIds;
	}

	@ParameterizedTest(name = "{0} chunks of {1} bytes and a maximum request size of {2} bytes uploads batches of {3} chunks")
	@CsvSource({
			"7, 10, 25, '3,3,1'",
			"6, 10, 25, '3,3'",
			"5, 30, 25, '1,1,1,1,1'",
			"4, 10, 100, '4'",
			"1, 10, 25, '1'"
	})
	void splitsChunksInBatches(final int chunkCount, final long payloadSize, final long maxRequestBodySize, final String expectedBatchSizes) {
		mockPayloads(chunkCount, payloadSize);

		createService(maxRequestBodySize).upload(electionEventId, verificationCardSetId);

		final List<Integer> batchSizes = Arrays.stream(expectedBatchSizes.split(",")).map(Integer::parseInt).toList();
		final List<List<Integer>> uploadedChunkIds = captureUploadedChunkIds(batchSizes.size());

		int nextChunkId = 0;
		final List<List<Integer>> expectedChunkIds = new ArrayList<>();
		for (final int batchSize : batchSizes) {
			final List<Integer> batch = new ArrayList<>();
			for (int i = 0; i < batchSize; i++) {
				batch.add(nextChunkId++);
			}
			expectedChunkIds.add(batch);
		}

		assertEquals(expectedChunkIds, uploadedChunkIds);
		verify(setupComponentCMTablePayloadService, times(chunkCount)).load(eq(electionEventId), eq(verificationCardSetId), anyInt());
	}

	@Test
	@DisplayName("no chunk does not upload anything")
	void noChunk() {
		mockPayloads(0, 10L);

		createService(MAX_REQUEST_BODY_SIZE).upload(electionEventId, verificationCardSetId);

		verify(uploadReturnCodesMappingTableRepository, times(0)).upload(anyString(), anyString(), any());
	}

	@Test
	@DisplayName("a failing upload propagates the exception")
	void failingUpload() {
		mockPayloads(2, 10L);
		doThrow(IllegalStateException.class).when(uploadReturnCodesMappingTableRepository).upload(anyString(), anyString(), any());

		final UploadReturnCodesMappingTableService uploadReturnCodesMappingTableService = createService(MAX_REQUEST_BODY_SIZE);

		assertThrowsExactly(IllegalStateException.class,
				() -> uploadReturnCodesMappingTableService.upload(electionEventId, verificationCardSetId));
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void nullParams() {
		final UploadReturnCodesMappingTableService uploadReturnCodesMappingTableService = createService(MAX_REQUEST_BODY_SIZE);

		assertAll(
				() -> assertThrowsExactly(NullPointerException.class, () -> uploadReturnCodesMappingTableService.upload(null, verificationCardSetId)),
				() -> assertThrowsExactly(NullPointerException.class, () -> uploadReturnCodesMappingTableService.upload(electionEventId, null))
		);

		verifyNoInteractions(setupComponentCMTablePayloadService, uploadReturnCodesMappingTableRepository);
	}

	@Test
	@DisplayName("invalid ids throws FailedValidationException")
	void invalidIds() {
		final UploadReturnCodesMappingTableService uploadReturnCodesMappingTableService = createService(MAX_REQUEST_BODY_SIZE);

		assertAll(
				() -> assertThrowsExactly(FailedValidationException.class, () -> uploadReturnCodesMappingTableService.upload(INVALID_ID,
						verificationCardSetId)),
				() -> assertThrowsExactly(FailedValidationException.class, () -> uploadReturnCodesMappingTableService.upload(electionEventId, INVALID_ID))
		);

		verifyNoInteractions(setupComponentCMTablePayloadService, uploadReturnCodesMappingTableRepository);
	}

}
