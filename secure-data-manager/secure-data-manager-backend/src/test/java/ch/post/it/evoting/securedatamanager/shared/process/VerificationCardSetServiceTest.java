/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("VerificationCardSetService")
class VerificationCardSetServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static VerificationCardSetRepository verificationCardSetRepository;
	private static VerificationCardSetStateRepository verificationCardSetStateRepository;
	private static VerificationCardSetService verificationCardSetService;

	@BeforeAll
	static void setUpAll() {
		verificationCardSetRepository = mock(VerificationCardSetRepository.class);
		verificationCardSetStateRepository = mock(VerificationCardSetStateRepository.class);
		verificationCardSetService = new VerificationCardSetService(verificationCardSetRepository, verificationCardSetStateRepository);
	}

	@Nested
	@DisplayName("getVerificationCardSetsForPreComputation")
	class GetVerificationCardSetsForPreComputationTest {

		private String verificationCardSetId;
		private VerificationCardSetStateEntity stateEntity;
		private VerificationCardSetEntity entity;

		@BeforeEach
		void setUp() {
			reset(verificationCardSetRepository, verificationCardSetStateRepository);
			verificationCardSetId = uuidGenerator.generate();
			stateEntity = new VerificationCardSetStateEntity(verificationCardSetId, Status.READY.name());
			entity = new VerificationCardSetEntity(verificationCardSetId, null, null, "", "", "", 10, null);
		}

		@Test
		@DisplayName("transitions the ready sets to PRECOMPUTING and returns them")
		void transitionsReadySets() {
			when(verificationCardSetStateRepository.findAllIdsByStatus(Status.READY.name())).thenReturn(List.of(verificationCardSetId));
			when(verificationCardSetStateRepository.findById(verificationCardSetId)).thenReturn(Optional.of(stateEntity));
			when(verificationCardSetRepository.findAllByVerificationCardSetIdIn(List.of(verificationCardSetId))).thenReturn(List.of(entity));

			final ImmutableList<VerificationCardSetEntity> result = verificationCardSetService.getVerificationCardSetsForPreComputation();

			assertEquals(1, result.size());
			assertEquals(verificationCardSetId, result.get(0).getVerificationCardSetId());
			assertEquals(Status.PRECOMPUTING.name(), stateEntity.getStatus());
			verify(verificationCardSetStateRepository).save(stateEntity);
		}

		@Test
		@DisplayName("with no ready set does not change any status and returns empty")
		void noReadySet() {
			when(verificationCardSetStateRepository.findAllIdsByStatus(Status.READY.name())).thenReturn(List.of());
			when(verificationCardSetRepository.findAllByVerificationCardSetIdIn(List.of())).thenReturn(List.of());

			final ImmutableList<VerificationCardSetEntity> result = verificationCardSetService.getVerificationCardSetsForPreComputation();

			assertTrue(result.isEmpty());
			verify(verificationCardSetStateRepository, never()).save(any());
		}
	}

	@Nested
	@DisplayName("exists")
	class ExistsTest {

		private String verificationCardSetId;

		@BeforeEach
		void setUp() {
			reset(verificationCardSetRepository, verificationCardSetStateRepository);
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("returns the repository result")
		void returnsRepositoryResult() {
			when(verificationCardSetRepository.existsById(verificationCardSetId)).thenReturn(true);

			assertTrue(verificationCardSetService.exists(verificationCardSetId));
		}

		@Test
		@DisplayName("with an invalid id throws FailedValidationException")
		void invalidId() {
			assertThrows(FailedValidationException.class, () -> verificationCardSetService.exists("invalidId"));
		}
	}

	@Nested
	@DisplayName("getVerificationCardSet")
	class GetVerificationCardSetTest {

		private String verificationCardSetId;
		private VerificationCardSetEntity entity;

		@BeforeEach
		void setUp() {
			reset(verificationCardSetRepository, verificationCardSetStateRepository);
			verificationCardSetId = uuidGenerator.generate();
			entity = new VerificationCardSetEntity(verificationCardSetId, null, null, "", "", "", 10, null);
		}

		@Test
		@DisplayName("returns the verification card set when it exists")
		void returnsExistingSet() {
			when(verificationCardSetRepository.findById(verificationCardSetId)).thenReturn(Optional.of(entity));

			assertEquals(entity, verificationCardSetService.getVerificationCardSet(verificationCardSetId));
		}

		@Test
		@DisplayName("with an unknown id throws IllegalStateException")
		void unknownId() {
			when(verificationCardSetRepository.findById(verificationCardSetId)).thenReturn(Optional.empty());

			assertThrows(IllegalStateException.class, () -> verificationCardSetService.getVerificationCardSet(verificationCardSetId));
		}

		@Test
		@DisplayName("with an invalid id throws FailedValidationException")
		void invalidId() {
			assertThrows(FailedValidationException.class, () -> verificationCardSetService.getVerificationCardSet("invalidId"));
		}
	}

	@Nested
	@DisplayName("updateStatus")
	class UpdateStatusTest {

		private String verificationCardSetId;
		private VerificationCardSetStateEntity stateEntity;

		@BeforeEach
		void setUp() {
			reset(verificationCardSetRepository, verificationCardSetStateRepository);
			verificationCardSetId = uuidGenerator.generate();
			stateEntity = new VerificationCardSetStateEntity(verificationCardSetId, Status.READY.name());
		}

		@Test
		@DisplayName("updates and saves the status of an existing verification card set")
		void updatesExistingSet() {
			when(verificationCardSetStateRepository.findById(verificationCardSetId)).thenReturn(Optional.of(stateEntity));

			verificationCardSetService.updateStatus(verificationCardSetId, Status.PRECOMPUTED);

			assertEquals(Status.PRECOMPUTED.name(), stateEntity.getStatus());
			verify(verificationCardSetStateRepository).save(stateEntity);
		}

		@Test
		@DisplayName("with an unknown id throws IllegalStateException")
		void unknownId() {
			when(verificationCardSetStateRepository.findById(verificationCardSetId)).thenReturn(Optional.empty());

			assertThrows(IllegalStateException.class, () -> verificationCardSetService.updateStatus(verificationCardSetId, Status.PRECOMPUTED));
		}

		@Test
		@DisplayName("with an invalid id throws FailedValidationException")
		void invalidId() {
			assertThrows(FailedValidationException.class, () -> verificationCardSetService.updateStatus("invalidId", Status.PRECOMPUTED));
		}
	}
}
