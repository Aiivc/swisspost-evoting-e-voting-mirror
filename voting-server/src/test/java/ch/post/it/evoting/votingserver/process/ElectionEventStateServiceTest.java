/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.base.Throwables;

import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Election event state service")
class ElectionEventStateServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	@Mock
	private ElectionEventStateRepository electionEventStateRepository;

	@InjectMocks
	private ElectionEventStateService electionEventStateService;

	@Nested
	@DisplayName("getting election event state")
	class GetElectionEventStateTest {

		private String electionEventId;

		@BeforeEach
		void setup() {
			reset(electionEventStateRepository);

			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("with null election event id throws NullPointerException")
		void nullElectionEventIdThrows() {
			assertThrows(NullPointerException.class, () -> electionEventStateService.getElectionEventState(null));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class, () -> electionEventStateService.getElectionEventState("invalid"));
		}

		@Test
		@DisplayName("returns INITIAL state")
		void existingReturnsInitialState() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			final ElectionEventState electionEventState = electionEventStateService.getElectionEventState(electionEventId);
			assertEquals(ElectionEventState.INITIAL, electionEventState);
		}

		@Test
		@DisplayName("of non existing election throws")
		void nonExistingElectionThrows() {
			final String nonExistingElectionEventId = uuidGenerator.generate();

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electionEventStateService.getElectionEventState(nonExistingElectionEventId));

			final String errorMessage = String.format("Election event state not found. [electionEventId: %s]", nonExistingElectionEventId);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

	}

	@Nested
	@DisplayName("updating election event state")
	class UpdateElectionEventStateTest {

		private String electionEventId;

		@BeforeEach
		void setup() {
			reset(electionEventStateRepository);

			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("with null parameters throws NullPointerException")
		void nullParametersThrows() {
			assertThrows(NullPointerException.class, () -> electionEventStateService.updateElectionEventState(null, ElectionEventState.CONFIGURED));
			assertThrows(NullPointerException.class, () -> electionEventStateService.updateElectionEventState(electionEventId, null));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class,
					() -> electionEventStateService.updateElectionEventState("invalid", ElectionEventState.CONFIGURED));
		}

		@Test
		@DisplayName("with invalid state transition throws IllegalStateException")
		void invalidStateTransitionThrows() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			final ElectionEventState newElectionEventState = ElectionEventState.INITIAL;
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electionEventStateService.updateElectionEventState(electionEventId, newElectionEventState));

			final String errorMessage = String.format("Invalid state transition. [current: %s, next: %s]", ElectionEventState.INITIAL,
					newElectionEventState);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("correctly updates state")
		void correctlyUpdatesState() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			final ElectionEventState newElectionEventState = ElectionEventState.CONFIGURED;
			electionEventStateService.updateElectionEventState(electionEventId, newElectionEventState);

			assertEquals(newElectionEventState, electionEventStateEntity.getState());
			verify(electionEventStateRepository).save(electionEventStateEntity);
		}

	}

	@Nested
	@DisplayName("checking the setup phase")
	class CheckInSetupPhaseTest {

		private String electionEventId;

		@BeforeEach
		void setup() {
			reset(electionEventStateRepository);

			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("with null election event id throws NullPointerException")
		void nullElectionEventIdThrows() {
			assertThrows(NullPointerException.class, () -> electionEventStateService.checkInSetupPhase(null));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class, () -> electionEventStateService.checkInSetupPhase("invalid"));
		}

		@Test
		@DisplayName("passes for an INITIAL election event")
		void initialPasses() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			assertDoesNotThrow(() -> electionEventStateService.checkInSetupPhase(electionEventId));
		}

		@Test
		@DisplayName("throws for a CONFIGURED election event")
		void configuredThrows() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			electionEventStateEntity.setState(ElectionEventState.CONFIGURED);
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electionEventStateService.checkInSetupPhase(electionEventId));

			final String errorMessage = String.format("The election event is not in the setup phase. [electionEventId: %s, state: %s]",
					electionEventId, ElectionEventState.CONFIGURED);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("fails closed and throws when no state exists")
		void missingStateThrows() {
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.empty());

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electionEventStateService.checkInSetupPhase(electionEventId));

			final String errorMessage = String.format("Election event state not found. [electionEventId: %s]", electionEventId);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

	}

	@Nested
	@DisplayName("listing the configured election events")
	class GetConfiguredElectionEventIdsTest {

		@BeforeEach
		void setup() {
			reset(electionEventStateRepository);
		}

		@Test
		@DisplayName("returns an empty set when no election event is configured")
		void returnsEmptySet() {
			when(electionEventStateRepository.findAllByState(ElectionEventState.CONFIGURED)).thenReturn(List.of());

			assertTrue(electionEventStateService.getConfiguredElectionEventIds().isEmpty());
		}

	}

	@Nested
	@DisplayName("checking whether the election event is configured")
	class IsConfiguredTest {

		private String electionEventId;

		@BeforeEach
		void setup() {
			reset(electionEventStateRepository);

			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("with null election event id throws NullPointerException")
		void nullElectionEventIdThrows() {
			assertThrows(NullPointerException.class, () -> electionEventStateService.isConfigured(null));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class, () -> electionEventStateService.isConfigured("invalid"));
		}

		@Test
		@DisplayName("returns true for a CONFIGURED election event")
		void configuredReturnsTrue() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			electionEventStateEntity.setState(ElectionEventState.CONFIGURED);
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			assertTrue(electionEventStateService.isConfigured(electionEventId));
		}

		@Test
		@DisplayName("returns false for an INITIAL election event")
		void initialReturnsFalse() {
			final ElectionEventStateEntity electionEventStateEntity = new ElectionEventStateEntity();
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.of(electionEventStateEntity));

			assertFalse(electionEventStateService.isConfigured(electionEventId));
		}

		@Test
		@DisplayName("fails closed and throws when no state exists")
		void missingStateThrowsWhenCheckingConfigured() {
			when(electionEventStateRepository.findById(electionEventId)).thenReturn(Optional.empty());

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electionEventStateService.isConfigured(electionEventId));

			final String errorMessage = String.format("Election event state not found. [electionEventId: %s]", electionEventId);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

	}

}
