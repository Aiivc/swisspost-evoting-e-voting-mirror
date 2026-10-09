/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService;
import ch.post.it.evoting.securedatamanager.setup.process.generate.ControlComponentCodeSharesPayloadService.ControlComponentCodeSharesPayloadsChunk;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetService;

@DisplayName("CCRExponentiationProofsVerificationResultService")
@ExtendWith(MockitoExtension.class)
class CCRExponentiationProofsVerificationResultServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static Hash hash;

	private static final ControlComponentCodeSharesPayloadService controlComponentCodeSharesPayloadService = mock(
			ControlComponentCodeSharesPayloadService.class);
	private static final CCRExponentiationProofsVerificationResultRepository repository = mock(
			CCRExponentiationProofsVerificationResultRepository.class);
	private static final VerificationCardSetService verificationCardSetService = mock(VerificationCardSetService.class);

	private static CCRExponentiationProofsVerificationResultService service;
	private static ControlComponentCodeSharesPayloadGenerator payloadGenerator;

	@BeforeAll
	static void setUpAll() {
		hash = HashFactory.createHash();
		payloadGenerator = new ControlComponentCodeSharesPayloadGenerator();
		service = new CCRExponentiationProofsVerificationResultService(hash, BaseEncodingFactory.createBase64(),
				controlComponentCodeSharesPayloadService, repository, verificationCardSetService);
	}

	@Nested
	@DisplayName("saveResult with")
	class SaveResult {

		private ImmutableList<ControlComponentCodeSharesPayload> ccPayloads;
		private String electionEventId;
		private String verificationCardSetId;
		private int chunkId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			chunkId = 0;
			ccPayloads = payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);
		}

		@Test
		@DisplayName("valid parameters does not throw and persists entity")
		void validParams() {
			assertDoesNotThrow(() -> service.saveResult(true, ccPayloads, electionEventId, verificationCardSetId, chunkId));
			verify(repository).save(any(CCRExponentiationProofsVerificationResultEntity.class));
		}

		@Test
		@DisplayName("null payloads throws NullPointerException")
		void nullPayloads() {
			assertThrows(NullPointerException.class, () -> service.saveResult(true, null, electionEventId, verificationCardSetId, chunkId));
		}
	}

	@Nested
	@DisplayName("verifyAllResults with")
	class VerifyAllResults {

		private String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null election event id throws")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> service.verifyAllResults(null));
		}

		@Test
		@DisplayName("invalid election event id throws")
		void invalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> service.verifyAllResults("invalid"));
		}

		@Test
		@DisplayName("an entity referencing a verification card set outside the authoritative list throws IllegalStateException")
		void entityReferencingUnknownVerificationCardSetThrows() {
			final String verificationCardSetIdA = uuidGenerator.generate();
			final String verificationCardSetIdB = uuidGenerator.generate();

			final Path chunkPathA0 = Path.of("fake-path-a-0");
			final Path chunkPathA1 = Path.of("fake-path-a-1");
			final ImmutableList<Path> chunkPathsA = ImmutableList.of(chunkPathA0, chunkPathA1);

			final int chunkIdA = 0;
			final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
					payloadGenerator.generate(electionEventId, verificationCardSetIdA, chunkIdA, 10, 3);
			final CCRExponentiationProofsVerificationResultPayload payload =
					new CCRExponentiationProofsVerificationResultPayload(true, ccPayloads);
			final ImmutableByteArray payloadHash = hash.recursiveHash(payload);

			when(controlComponentCodeSharesPayloadService.getChunkId(chunkPathA0)).thenReturn(chunkIdA);
			when(controlComponentCodeSharesPayloadService.getChunkId(chunkPathA1)).thenReturn(1);
			when(controlComponentCodeSharesPayloadService.load(chunkPathA0))
					.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkIdA));

			final CCRExponentiationProofsVerificationResultEntity validEntity = new CCRExponentiationProofsVerificationResultEntity(
					electionEventId, verificationCardSetIdA, chunkIdA, true,
					BaseEncodingFactory.createBase64().base64Encode(payloadHash));

			final CCRExponentiationProofsVerificationResultEntity bogusEntity = new CCRExponentiationProofsVerificationResultEntity(
					electionEventId, verificationCardSetIdB, 0, true, "irrelevant-hash");

			when(repository.findByElectionEventId(electionEventId)).thenReturn(List.of(validEntity, bogusEntity));
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetIdA));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetIdA))
					.thenReturn(chunkPathsA);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> service.verifyAllResults(electionEventId));

			assertEquals("No control component code shares payloads found. [electionEventId: %s, verificationCardSetId: %s, chunkId: 0]"
					.formatted(electionEventId, verificationCardSetIdB), Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("no stored results throws IllegalStateException")
		void noResults() {
			final String verificationCardSetId = uuidGenerator.generate();
			final Path fakePath = Path.of("fake-path");

			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetId));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
					.thenReturn(ImmutableList.of(fakePath));
			when(repository.findByElectionEventId(electionEventId)).thenReturn(Collections.emptyList());

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> service.verifyAllResults(electionEventId));
			assertEquals("Incomplete verification results. [expected: 1, actual: 0, electionEventId: %s]".formatted(electionEventId),
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("valid stored result with matching hash does not throw")
		void validResult() {
			final String verificationCardSetId = uuidGenerator.generate();
			final int chunkId = 0;
			final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
					payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);

			// Compute the expected hash.
			final CCRExponentiationProofsVerificationResultPayload payload =
					new CCRExponentiationProofsVerificationResultPayload(true, ccPayloads);
			final ImmutableByteArray payloadHash = hash.recursiveHash(payload);

			final CCRExponentiationProofsVerificationResultEntity entity = new CCRExponentiationProofsVerificationResultEntity(
					electionEventId, verificationCardSetId, chunkId, true,
					BaseEncodingFactory.createBase64().base64Encode(payloadHash));

			when(repository.findByElectionEventId(electionEventId)).thenReturn(List.of(entity));

			// Stub the VCS service so that the expected chunk count is 1.
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetId));

			// Mock loading the payloads from disk.
			final Path fakePath = Path.of("fake-path");
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
					.thenReturn(ImmutableList.of(fakePath));
			when(controlComponentCodeSharesPayloadService.getChunkId(fakePath)).thenReturn(chunkId);
			when(controlComponentCodeSharesPayloadService.load(fakePath))
					.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkId));

			assertDoesNotThrow(() -> service.verifyAllResults(electionEventId));
		}

		@Test
		@DisplayName("tampered hash throws IllegalStateException")
		void tamperedHash() {
			final String verificationCardSetId = uuidGenerator.generate();
			final int chunkId = 0;
			final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
					payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);

			// Store with a wrong hash.
			final ImmutableByteArray wrongHash = new ImmutableByteArray("wrong-hash-value".getBytes());

			final CCRExponentiationProofsVerificationResultEntity entity = new CCRExponentiationProofsVerificationResultEntity(
					electionEventId, verificationCardSetId, chunkId, true,
					BaseEncodingFactory.createBase64().base64Encode(wrongHash));

			when(repository.findByElectionEventId(electionEventId)).thenReturn(List.of(entity));

			// Stub the VCS service so that the expected chunk count is 1.
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetId));

			// Mock loading the payloads from disk.
			final Path fakePath = Path.of("fake-path");
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
					.thenReturn(ImmutableList.of(fakePath));
			when(controlComponentCodeSharesPayloadService.getChunkId(fakePath)).thenReturn(chunkId);
			when(controlComponentCodeSharesPayloadService.load(fakePath))
					.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkId));

			assertThrows(IllegalStateException.class, () -> service.verifyAllResults(electionEventId));
		}

		@Test
		@DisplayName("result false throws IllegalStateException")
		void resultFalse() {
			final String verificationCardSetId = uuidGenerator.generate();
			final int chunkId = 0;
			final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
					payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);

			// Compute the hash with result = false.
			final CCRExponentiationProofsVerificationResultPayload payload =
					new CCRExponentiationProofsVerificationResultPayload(false, ccPayloads);
			final ImmutableByteArray payloadHash = hash.recursiveHash(payload);

			final CCRExponentiationProofsVerificationResultEntity entity = new CCRExponentiationProofsVerificationResultEntity(
					electionEventId, verificationCardSetId, chunkId, false,
					BaseEncodingFactory.createBase64().base64Encode(payloadHash));

			when(repository.findByElectionEventId(electionEventId)).thenReturn(List.of(entity));

			// Stub the VCS service so that the expected chunk count is 1.
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetId));

			// Mock loading the payloads from disk.
			final Path fakePath = Path.of("fake-path");
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
					.thenReturn(ImmutableList.of(fakePath));
			when(controlComponentCodeSharesPayloadService.getChunkId(fakePath)).thenReturn(chunkId);
			when(controlComponentCodeSharesPayloadService.load(fakePath))
					.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkId));

			assertThrows(IllegalStateException.class, () -> service.verifyAllResults(electionEventId));
		}

		@Test
		@DisplayName("one tampered entity among many is still detected")
		void tamperedEntityAmongManyThrows() {
			final String verificationCardSetId = uuidGenerator.generate();
			final int numberOfChunks = 8;

			buildEntitiesWithTamperedHashes(verificationCardSetId, numberOfChunks, Set.of(3));

			// A single tampered entity, mixed in with many valid ones and verified in parallel, must still be detected. A refactor that
			// swallowed a failure inside the parallel region, for instance by wrapping verifyEntity in a try/catch, would be caught here.
			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> service.verifyAllResults(electionEventId));

			assertEquals("The recomputed hash does not match the stored hash. [electionEventId: %s, verificationCardSetId: %s, chunkId: 3]"
					.formatted(electionEventId, verificationCardSetId), Throwables.getRootCause(exception).getMessage());
		}

		private void buildEntitiesWithTamperedHashes(final String verificationCardSetId, final int numberOfChunks,
				final Set<Integer> tamperedChunkIds) {
			final ImmutableList<Path> chunkPaths = IntStream.range(0, numberOfChunks)
					.mapToObj(chunkId -> Path.of("fake-path-" + chunkId))
					.collect(toImmutableList());

			final List<CCRExponentiationProofsVerificationResultEntity> entities = IntStream.range(0, numberOfChunks)
					.mapToObj(chunkId -> {
						final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
								payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);
						final CCRExponentiationProofsVerificationResultPayload payload =
								new CCRExponentiationProofsVerificationResultPayload(true, ccPayloads);
						final ImmutableByteArray correctHash = hash.recursiveHash(payload);
						final ImmutableByteArray storedHash = tamperedChunkIds.contains(chunkId)
								? new ImmutableByteArray(("wrong-hash-" + chunkId).getBytes(StandardCharsets.UTF_8))
								: correctHash;

						final Path chunkPath = chunkPaths.get(chunkId);
						when(controlComponentCodeSharesPayloadService.getChunkId(chunkPath)).thenReturn(chunkId);
						when(controlComponentCodeSharesPayloadService.load(chunkPath))
								.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkId));

						return new CCRExponentiationProofsVerificationResultEntity(
								electionEventId, verificationCardSetId, chunkId, true,
								BaseEncodingFactory.createBase64().base64Encode(storedHash));
					})
					.toList();

			when(repository.findByElectionEventId(electionEventId)).thenReturn(entities);
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetId));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
					.thenReturn(chunkPaths);
		}

		@Test
		@DisplayName("multiple chunks of the same verification card set load the chunk paths only once")
		void multipleChunksSameVerificationCardSetLoadPathsOnce() {
			final String verificationCardSetId = uuidGenerator.generate();
			final int numberOfChunks = 5;

			final ImmutableList<Path> chunkPaths = IntStream.range(0, numberOfChunks)
					.mapToObj(chunkId -> Path.of("fake-path-" + chunkId))
					.collect(toImmutableList());

			final List<CCRExponentiationProofsVerificationResultEntity> entities = IntStream.range(0, numberOfChunks)
					.mapToObj(chunkId -> {
						final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
								payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);
						final CCRExponentiationProofsVerificationResultPayload payload =
								new CCRExponentiationProofsVerificationResultPayload(true, ccPayloads);
						final ImmutableByteArray payloadHash = hash.recursiveHash(payload);

						final Path chunkPath = chunkPaths.get(chunkId);
						when(controlComponentCodeSharesPayloadService.getChunkId(chunkPath)).thenReturn(chunkId);
						when(controlComponentCodeSharesPayloadService.load(chunkPath))
								.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkId));

						return new CCRExponentiationProofsVerificationResultEntity(
								electionEventId, verificationCardSetId, chunkId, true,
								BaseEncodingFactory.createBase64().base64Encode(payloadHash));
					})
					.toList();

			when(repository.findByElectionEventId(electionEventId)).thenReturn(entities);
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId)).thenReturn(ImmutableList.of(verificationCardSetId));
			when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
					.thenReturn(chunkPaths);

			assertDoesNotThrow(() -> service.verifyAllResults(electionEventId));

			verify(controlComponentCodeSharesPayloadService, times(1)).findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId);
		}

		@Test
		@DisplayName("entities spanning multiple verification card sets are all verified and each set's chunk paths are loaded once")
		void multipleVerificationCardSetsLoadPathsOncePerSet() {
			final String verificationCardSetIdA = uuidGenerator.generate();
			final String verificationCardSetIdB = uuidGenerator.generate();
			final int chunksPerSet = 3;

			final List<CCRExponentiationProofsVerificationResultEntity> entities = new ArrayList<>();

			for (final String verificationCardSetId : List.of(verificationCardSetIdA, verificationCardSetIdB)) {
				final ImmutableList<Path> chunkPaths = IntStream.range(0, chunksPerSet)
						.mapToObj(chunkId -> Path.of(verificationCardSetId + "-" + chunkId))
						.collect(toImmutableList());

				for (int chunkId = 0; chunkId < chunksPerSet; chunkId++) {
					final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads =
							payloadGenerator.generate(electionEventId, verificationCardSetId, chunkId, 10, 3);
					final CCRExponentiationProofsVerificationResultPayload payload =
							new CCRExponentiationProofsVerificationResultPayload(true, ccPayloads);
					final ImmutableByteArray payloadHash = hash.recursiveHash(payload);

					final Path chunkPath = chunkPaths.get(chunkId);
					when(controlComponentCodeSharesPayloadService.getChunkId(chunkPath)).thenReturn(chunkId);
					when(controlComponentCodeSharesPayloadService.load(chunkPath))
							.thenReturn(new ControlComponentCodeSharesPayloadsChunk(ccPayloads, chunkId));

					entities.add(new CCRExponentiationProofsVerificationResultEntity(
							electionEventId, verificationCardSetId, chunkId, true,
							BaseEncodingFactory.createBase64().base64Encode(payloadHash)));
				}

				when(controlComponentCodeSharesPayloadService.findAllPathsOrderedByChunkId(electionEventId, verificationCardSetId))
						.thenReturn(chunkPaths);
			}

			when(repository.findByElectionEventId(electionEventId)).thenReturn(entities);
			when(verificationCardSetService.getVerificationCardSetIds(electionEventId))
					.thenReturn(ImmutableList.of(verificationCardSetIdA, verificationCardSetIdB));

			assertDoesNotThrow(() -> service.verifyAllResults(electionEventId));

			verify(controlComponentCodeSharesPayloadService, times(1)).findAllPathsOrderedByChunkId(electionEventId, verificationCardSetIdA);
			verify(controlComponentCodeSharesPayloadService, times(1)).findAllPathsOrderedByChunkId(electionEventId, verificationCardSetIdB);
		}
	}

}
