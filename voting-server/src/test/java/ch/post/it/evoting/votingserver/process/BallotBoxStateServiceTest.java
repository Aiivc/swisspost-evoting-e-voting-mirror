/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("BallotBoxStateService")
class BallotBoxStateServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final String INVALID_BALLOT_BOX_ID = "invalid";

	private static BallotBoxStateRepository ballotBoxStateRepository;
	private static BallotBoxStateService ballotBoxStateService;

	private String ballotBoxId;

	@BeforeAll
	static void setUpAll() {
		ballotBoxStateRepository = mock(BallotBoxStateRepository.class);
		ballotBoxStateService = new BallotBoxStateService(ballotBoxStateRepository);
	}

	private void givenState(final BallotBoxStateEntity entity) {
		when(ballotBoxStateRepository.findById(ballotBoxId)).thenReturn(Optional.of(entity));
	}

	@Nested
	@DisplayName("saveBallotBoxStates with")
	class SaveBallotBoxStatesTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxStateRepository);
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> ballotBoxStateService.saveBallotBoxStates(null));
		}

		@Test
		@DisplayName("empty states throw an IllegalArgumentException and do not persist")
		void emptyStatesThrows() {
			final ImmutableList<BallotBoxStateEntity> ballotBoxStateEntities = ImmutableList.emptyList();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> ballotBoxStateService.saveBallotBoxStates(ballotBoxStateEntities));

			assertEquals("The ballot box states must not be empty.", exception.getMessage());
			verify(ballotBoxStateRepository, never()).saveAll(any());
		}

		@Test
		@DisplayName("valid states persists them")
		void persistsGivenStates() {
			ballotBoxStateService.saveBallotBoxStates(ImmutableList.of(new BallotBoxStateEntity(ballotBoxId)));

			verify(ballotBoxStateRepository).saveAll(any());
		}
	}

	@Nested
	@DisplayName("getStatus with")
	class GetStatusTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxStateRepository);
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> ballotBoxStateService.getStatus(null));
		}

		@Test
		@DisplayName("an invalid ballot box id throws a FailedValidationException")
		void invalidBallotBoxIdThrows() {
			assertThrows(FailedValidationException.class, () -> ballotBoxStateService.getStatus(INVALID_BALLOT_BOX_ID));
		}

		@Test
		@DisplayName("a known ballot box returns the persisted status")
		void returnsPersistedStatus() {
			givenState(new BallotBoxStateEntity(ballotBoxId));

			assertEquals(BallotBoxStatus.MIXING_NOT_STARTED, ballotBoxStateService.getStatus(ballotBoxId));
		}

		@Test
		@DisplayName("an unknown ballot box throws an IllegalStateException")
		void unknownBallotBoxThrows() {
			when(ballotBoxStateRepository.findById(ballotBoxId)).thenReturn(Optional.empty());

			assertThrows(IllegalStateException.class, () -> ballotBoxStateService.getStatus(ballotBoxId));
		}
	}

	@Nested
	@DisplayName("updateStatus with")
	class UpdateStatusTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxStateRepository);
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> ballotBoxStateService.updateStatus(null, BallotBoxStatus.MIXING));
			assertThrows(NullPointerException.class, () -> ballotBoxStateService.updateStatus(ballotBoxId, null));
		}

		@Test
		@DisplayName("an invalid ballot box id throws a FailedValidationException")
		void invalidBallotBoxIdThrows() {
			assertThrows(FailedValidationException.class, () -> ballotBoxStateService.updateStatus(INVALID_BALLOT_BOX_ID, BallotBoxStatus.MIXING));
		}

		@ParameterizedTest(name = "status {0}")
		@EnumSource(value = BallotBoxStatus.class, names = { "MIXING", "MIXED", "MIXING_ERROR" }, mode = EnumSource.Mode.EXCLUDE)
		@DisplayName("a status outside the mixing lifecycle throws an IllegalArgumentException and does not persist")
		void statusOutsideMixingLifecycleThrows(final BallotBoxStatus status) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> ballotBoxStateService.updateStatus(ballotBoxId, status));

			assertEquals(String.format("The ballot box status can only be updated to MIXING, MIXED or MIXING_ERROR. [status: %s]", status),
					exception.getMessage());
			verify(ballotBoxStateRepository, never()).save(any());
		}

		@ParameterizedTest(name = "from {0} to {1}")
		@CsvSource({ "MIXING_NOT_STARTED, MIXING", "MIXING_ERROR, MIXING", "MIXING, MIXING_ERROR", "MIXING, MIXED" })
		@DisplayName("a valid transition updates the status and persists")
		void validTransitionUpdatesStatusAndPersists(final BallotBoxStatus initialStatus, final BallotBoxStatus targetStatus) {
			final BallotBoxStateEntity entity = entityInStatus(initialStatus);
			givenState(entity);

			ballotBoxStateService.updateStatus(ballotBoxId, targetStatus);

			assertEquals(targetStatus, entity.getStatus());
			verify(ballotBoxStateRepository).save(entity);
		}

		@ParameterizedTest(name = "already in {0}")
		@EnumSource(value = BallotBoxStatus.class, names = { "MIXING", "MIXED" })
		@DisplayName("a mixing request on an already started or mixed ballot box is idempotent and does not persist")
		void mixingRequestIsIdempotent(final BallotBoxStatus initialStatus) {
			final BallotBoxStateEntity entity = entityInStatus(initialStatus);
			givenState(entity);

			ballotBoxStateService.updateStatus(ballotBoxId, BallotBoxStatus.MIXING);

			assertEquals(initialStatus, entity.getStatus());
			verify(ballotBoxStateRepository, never()).save(any());
		}

		@ParameterizedTest(name = "from {0} to {1}")
		@CsvSource({ "MIXING_NOT_STARTED, MIXING_ERROR", "MIXED, MIXING_ERROR", "MIXING_NOT_STARTED, MIXED", "MIXING_ERROR, MIXED" })
		@DisplayName("an invalid transition throws an IllegalStateException and does not persist")
		void invalidTransitionThrows(final BallotBoxStatus initialStatus, final BallotBoxStatus targetStatus) {
			final BallotBoxStateEntity entity = entityInStatus(initialStatus);
			givenState(entity);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> ballotBoxStateService.updateStatus(ballotBoxId, targetStatus));

			assertEquals(String.format("The ballot box status cannot be updated to the desired status. [ballotBoxId: %s, status: %s, currentStatus: %s]",
					ballotBoxId, targetStatus, initialStatus), exception.getMessage());
			verify(ballotBoxStateRepository, never()).save(any());
		}

		private BallotBoxStateEntity entityInStatus(final BallotBoxStatus initialStatus) {
			final BallotBoxStateEntity entity = new BallotBoxStateEntity(ballotBoxId);
			switch (initialStatus) {
				case MIXING -> entity.updateStatus(BallotBoxStatus.MIXING);
				case MIXING_ERROR -> {
					entity.updateStatus(BallotBoxStatus.MIXING);
					entity.updateStatus(BallotBoxStatus.MIXING_ERROR);
				}
				case MIXED -> {
					entity.updateStatus(BallotBoxStatus.MIXING);
					entity.updateStatus(BallotBoxStatus.MIXED);
				}
				default -> {
					// MIXING_NOT_STARTED: the entity already starts in this status.
				}
			}
			return entity;
		}
	}
}
