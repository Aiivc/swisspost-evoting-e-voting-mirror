/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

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

			// Stub the VCS service so computeExpectedChunkCount returns 1.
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

			// Stub the VCS service so computeExpectedChunkCount returns 1.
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

			// Stub the VCS service so computeExpectedChunkCount returns 1.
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
	}

}
