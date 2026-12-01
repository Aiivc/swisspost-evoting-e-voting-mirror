/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import static ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation.MAXIMUM_GRACE_PERIOD;
import static ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation.MINIMUM_GRACE_PERIOD;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.post.it.evoting.cryptoprimitives.internal.math.TestRandomService;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("BallotBoxClosingData")
class BallotBoxClosingDataTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final TestRandomService randomService = new TestRandomService();
	private static final LocalDateTime REFERENCE_TIME = LocalDateTime.of(2026, 1, 1, 0, 0);
	private static final int MAXIMUM_OFFSET_SECONDS = 365 * 24 * 3600;

	private static LocalDateTime randomTimeAfter(final LocalDateTime time) {
		return time.plusSeconds(randomService.genRandomInteger(1, MAXIMUM_OFFSET_SECONDS));
	}

	@Nested
	@DisplayName("constructor called with")
	class ConstructorTest {

		private String id;
		private LocalDateTime finishTime;
		private boolean test;
		private int gracePeriod;

		@BeforeEach
		void setUp() {
			id = uuidGenerator.generate();
			finishTime = randomTimeAfter(REFERENCE_TIME);
			test = randomService.genRandomInteger(0, 2) == 1;
			gracePeriod = randomService.genRandomInteger(MINIMUM_GRACE_PERIOD, MAXIMUM_GRACE_PERIOD);
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrowsExactly(NullPointerException.class, () -> new BallotBoxClosingData(null, finishTime, test, gracePeriod)),
					() -> assertThrowsExactly(NullPointerException.class, () -> new BallotBoxClosingData(id, null, test, gracePeriod))
			);
		}

		@Test
		@DisplayName("valid parameters does not throw and keeps the values")
		void validParams() {
			final BallotBoxClosingData ballotBoxClosingData = assertDoesNotThrow(() -> new BallotBoxClosingData(id, finishTime, test, gracePeriod));

			assertAll(
					() -> assertEquals(id, ballotBoxClosingData.id()),
					() -> assertEquals(finishTime, ballotBoxClosingData.finishTime()),
					() -> assertEquals(test, ballotBoxClosingData.test()),
					() -> assertEquals(gracePeriod, ballotBoxClosingData.gracePeriod())
			);
		}

		@ParameterizedTest
		@ValueSource(ints = { MINIMUM_GRACE_PERIOD, MAXIMUM_GRACE_PERIOD })
		@DisplayName("a grace period at the bounds does not throw")
		void gracePeriodAtBounds(final int boundGracePeriod) {
			assertDoesNotThrow(() -> new BallotBoxClosingData(id, finishTime, test, boundGracePeriod));
		}

		@ParameterizedTest
		@ValueSource(ints = { MINIMUM_GRACE_PERIOD - 1, MAXIMUM_GRACE_PERIOD + 1 })
		@DisplayName("a grace period out of bounds throws IllegalArgumentException")
		void gracePeriodOutOfBounds(final int invalidGracePeriod) {
			assertThrowsExactly(IllegalArgumentException.class, () -> new BallotBoxClosingData(id, finishTime, test, invalidGracePeriod));
		}

		@Test
		@DisplayName("an invalid id throws FailedValidationException")
		void invalidId() {
			assertThrowsExactly(FailedValidationException.class, () -> new BallotBoxClosingData("invalidId", finishTime, test, gracePeriod));
		}
	}

	@Nested
	@DisplayName("from called with")
	class FromTest {

		private BallotBoxEntity ballotBoxEntity;

		@BeforeEach
		void setUp() {
			final int gracePeriod = randomService.genRandomInteger(MINIMUM_GRACE_PERIOD, MAXIMUM_GRACE_PERIOD);
			final LocalDateTime startTime = randomTimeAfter(REFERENCE_TIME);
			final LocalDateTime finishTime = randomTimeAfter(startTime);
			final ElectionEventEntity electionEventEntity = new ElectionEventEntity(uuidGenerator.generate(), "title", "description", "alias",
					startTime, finishTime, gracePeriod);
			ballotBoxEntity = new BallotBoxEntity(uuidGenerator.generate(), electionEventEntity, "description", startTime, finishTime, gracePeriod,
					randomService.genRandomInteger(0, 2) == 1);
		}

		@Test
		@DisplayName("a ballot box entity maps the closing data")
		void validEntity() {
			final BallotBoxClosingData expected = new BallotBoxClosingData(ballotBoxEntity.getBallotBoxId(), ballotBoxEntity.getFinishTime(),
					ballotBoxEntity.isTest(), ballotBoxEntity.getGracePeriod());

			assertEquals(expected, BallotBoxClosingData.from(ballotBoxEntity));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> BallotBoxClosingData.from(null));
		}
	}
}
