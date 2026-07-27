/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("BallotBoxStateEntity")
class BallotBoxStateEntityTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new BallotBoxStateEntity(null));
		}

		@Test
		@DisplayName("an invalid ballot box id throws a FailedValidationException")
		void invalidBallotBoxId() {
			assertThrows(FailedValidationException.class, () -> new BallotBoxStateEntity("not-a-uuid"));
		}

		@Test
		@DisplayName("valid parameters start in the mixing not started status")
		void validParams() {
			final BallotBoxStateEntity ballotBoxStateEntity = assertDoesNotThrow(() -> new BallotBoxStateEntity(uuidGenerator.generate()));

			assertEquals(BallotBoxStatus.MIXING_NOT_STARTED, ballotBoxStateEntity.getStatus());
		}
	}

	@Nested
	@DisplayName("updateStatus with")
	class UpdateStatusTest {

		private BallotBoxStateEntity ballotBoxStateEntity;

		@BeforeEach
		void setUp() {
			ballotBoxStateEntity = new BallotBoxStateEntity(uuidGenerator.generate());
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> ballotBoxStateEntity.updateStatus(null));
		}

		@ParameterizedTest(name = "status {0} throws IllegalArgumentException")
		@EnumSource(value = BallotBoxStatus.class, names = { "MIXING", "MIXED", "MIXING_ERROR" }, mode = EnumSource.Mode.EXCLUDE)
		@DisplayName("a status outside the mixing lifecycle throws IllegalArgumentException")
		void statusOutsideMixingLifecycle(final BallotBoxStatus status) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> ballotBoxStateEntity.updateStatus(status));

			assertEquals(String.format("The ballot box status can only be updated to MIXING, MIXED or MIXING_ERROR. [status: %s]", status),
					exception.getMessage());
		}

		@ParameterizedTest(name = "status {0} is applied")
		@EnumSource(value = BallotBoxStatus.class, names = { "MIXING", "MIXED", "MIXING_ERROR" })
		@DisplayName("a mixing lifecycle status is applied")
		void mixingLifecycleStatus(final BallotBoxStatus status) {
			ballotBoxStateEntity.updateStatus(status);

			assertEquals(status, ballotBoxStateEntity.getStatus());
		}

		@Test
		@DisplayName("a new status advances the status date")
		void advancesStatusDate() {
			final LocalDateTime initialStatusDate = ballotBoxStateEntity.getStatusDate();
			await().pollDelay(Duration.ofMillis(1000)).until(() -> true);

			ballotBoxStateEntity.updateStatus(BallotBoxStatus.MIXING);

			assertTrue(initialStatusDate.isBefore(ballotBoxStateEntity.getStatusDate()));
		}
	}
}
