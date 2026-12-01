/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("BallotBoxService")
@SpringJUnitConfig(BallotBoxServiceTest.CachingTestConfig.class)
class BallotBoxServiceTest {

	private static final String ELECTION_EVENT_ID = "A3D790FD1AC543F9B0A05CA79A20C9E2";
	private static final String BALLOT_BOX_ID = "5040F6D96EF989E2DC1783CA28C65279";
	private static final String INVALID_ID = "invalidId";
	private static final String DESCRIPTION = "ballotBoxDescription";
	private static final LocalDateTime START_TIME = LocalDateTime.of(2026, 1, 1, 0, 0);
	private static final LocalDateTime FINISH_TIME = LocalDateTime.of(2026, 2, 1, 0, 0);
	private static final int GRACE_PERIOD = 900;
	private static final ImmutableList<BallotBoxStatus> DECRYPTED_STATUSES = ImmutableList.of(BallotBoxStatus.DECRYPTED);

	@Autowired
	private BallotBoxService ballotBoxService;

	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	@Autowired
	private BallotBoxStateRepository ballotBoxStateRepository;

	@Autowired
	private CacheManager cacheManager;

	@BeforeEach
	void setUp() {
		reset(ballotBoxRepository, ballotBoxStateRepository);
		cacheManager.getCacheNames().forEach(cacheName -> Objects.requireNonNull(cacheManager.getCache(cacheName)).clear());
	}

	private void stubBallotBoxEntity() {
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(ELECTION_EVENT_ID, "title", "description", "alias", START_TIME,
				FINISH_TIME, GRACE_PERIOD);
		final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity(BALLOT_BOX_ID, electionEventEntity, DESCRIPTION, START_TIME, FINISH_TIME,
				GRACE_PERIOD, false);

		when(ballotBoxRepository.findByElectionEventId(ELECTION_EVENT_ID)).thenReturn(List.of(ballotBoxEntity));
	}

	private void stubStatusChangedFromMixedToDecrypted() {
		when(ballotBoxStateRepository.findById(BALLOT_BOX_ID)).thenReturn(
				Optional.of(new BallotBoxStateEntity(BALLOT_BOX_ID, BallotBoxStatus.MIXED.name())),
				Optional.of(new BallotBoxStateEntity(BALLOT_BOX_ID, BallotBoxStatus.DECRYPTED.name())));
	}

	private static BallotBox ballotBox(final BallotBoxStatus status) {
		return new BallotBox(BALLOT_BOX_ID, DESCRIPTION, START_TIME, FINISH_TIME, false, GRACE_PERIOD, status.name());
	}

	@Configuration
	@EnableCaching
	@Import(BallotBoxService.class)
	static class CachingTestConfig {

		@Bean
		CacheManager cacheManager() {
			return new CaffeineCacheManager();
		}

		@Bean
		BallotBoxRepository ballotBoxRepository() {
			return mock(BallotBoxRepository.class);
		}

		@Bean
		BallotBoxStateRepository ballotBoxStateRepository() {
			return mock(BallotBoxStateRepository.class);
		}
	}

	@Nested
	@DisplayName("getBallotBoxes called with")
	class GetBallotBoxesTest {

		@BeforeEach
		void setUp() {
			stubBallotBoxEntity();
			stubStatusChangedFromMixedToDecrypted();
		}

		@Test
		@DisplayName("a status changed between two calls returns the current status each time")
		void statusChangedBetweenCalls() {
			final ImmutableList<BallotBox> before = ballotBoxService.getBallotBoxes(ELECTION_EVENT_ID);
			final ImmutableList<BallotBox> after = ballotBoxService.getBallotBoxes(ELECTION_EVENT_ID);

			assertAll(
					() -> assertEquals(ImmutableList.of(ballotBox(BallotBoxStatus.MIXED)), before),
					() -> assertEquals(ImmutableList.of(ballotBox(BallotBoxStatus.DECRYPTED)), after)
			);
		}

		@Test
		@DisplayName("an invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class, () -> ballotBoxService.getBallotBoxes(INVALID_ID));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> ballotBoxService.getBallotBoxes(null));
		}
	}

	@Nested
	@DisplayName("getBallotBoxesIdByStatus called with")
	class GetBallotBoxesIdByStatusTest {

		@BeforeEach
		void setUp() {
			stubBallotBoxEntity();
			stubStatusChangedFromMixedToDecrypted();
		}

		@Test
		@DisplayName("a status changed to decrypted between two calls returns the ballot box id only after the change")
		void statusChangedBetweenCalls() {
			final ImmutableList<String> before = ballotBoxService.getBallotBoxesIdByStatus(ELECTION_EVENT_ID, DECRYPTED_STATUSES);
			final ImmutableList<String> after = ballotBoxService.getBallotBoxesIdByStatus(ELECTION_EVENT_ID, DECRYPTED_STATUSES);

			assertAll(
					() -> assertEquals(ImmutableList.emptyList(), before),
					() -> assertEquals(ImmutableList.of(BALLOT_BOX_ID), after)
			);
		}

		@Test
		@DisplayName("an invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class, () -> ballotBoxService.getBallotBoxesIdByStatus(INVALID_ID, DECRYPTED_STATUSES));
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrowsExactly(NullPointerException.class, () -> ballotBoxService.getBallotBoxesIdByStatus(null, DECRYPTED_STATUSES)),
					() -> assertThrowsExactly(NullPointerException.class, () -> ballotBoxService.getBallotBoxesIdByStatus(ELECTION_EVENT_ID, null))
			);
		}
	}

	@Nested
	@DisplayName("getBallotBoxIds called with")
	class GetBallotBoxIdsTest {

		@BeforeEach
		void setUp() {
			when(ballotBoxRepository.findAllIdsByElectionEventId(ELECTION_EVENT_ID)).thenReturn(List.of(BALLOT_BOX_ID));
		}

		@Test
		@DisplayName("repeated calls return the ballot box ids and read the database once")
		void repeatedCallsReadDatabaseOnce() {
			final ImmutableList<String> first = ballotBoxService.getBallotBoxIds(ELECTION_EVENT_ID);
			final ImmutableList<String> second = ballotBoxService.getBallotBoxIds(ELECTION_EVENT_ID);

			assertAll(
					() -> assertEquals(ImmutableList.of(BALLOT_BOX_ID), first),
					() -> assertEquals(ImmutableList.of(BALLOT_BOX_ID), second)
			);
			verify(ballotBoxRepository, times(1)).findAllIdsByElectionEventId(ELECTION_EVENT_ID);
		}

		@Test
		@DisplayName("an invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class, () -> ballotBoxService.getBallotBoxIds(INVALID_ID));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> ballotBoxService.getBallotBoxIds(null));
		}
	}

	@Nested
	@DisplayName("getBallotBoxesClosingData called with")
	class GetBallotBoxesClosingDataTest {

		@BeforeEach
		void setUp() {
			stubBallotBoxEntity();
		}

		@Test
		@DisplayName("repeated calls return the workflow data of every ballot box and read the database once")
		void repeatedCallsReadDatabaseOnce() {
			final ImmutableList<BallotBoxClosingData> expected = ImmutableList.of(
					new BallotBoxClosingData(BALLOT_BOX_ID, FINISH_TIME, false, GRACE_PERIOD));

			final ImmutableList<BallotBoxClosingData> first = ballotBoxService.getBallotBoxesClosingData(ELECTION_EVENT_ID);
			final ImmutableList<BallotBoxClosingData> second = ballotBoxService.getBallotBoxesClosingData(ELECTION_EVENT_ID);

			assertAll(
					() -> assertEquals(expected, first),
					() -> assertEquals(expected, second)
			);
			verify(ballotBoxRepository, times(1)).findByElectionEventId(ELECTION_EVENT_ID);
		}

		@Test
		@DisplayName("an invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class, () -> ballotBoxService.getBallotBoxesClosingData(INVALID_ID));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> ballotBoxService.getBallotBoxesClosingData(null));
		}
	}
}
