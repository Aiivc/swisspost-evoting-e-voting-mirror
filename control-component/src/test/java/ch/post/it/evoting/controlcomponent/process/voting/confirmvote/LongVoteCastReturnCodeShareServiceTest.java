/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

package ch.post.it.evoting.controlcomponent.process.voting.confirmvote;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.base.Throwables;

import ch.post.it.evoting.controlcomponent.domain.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.domain.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.domain.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.service.BallotBoxService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventContextService;
import ch.post.it.evoting.controlcomponent.service.VerificationCardService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;

@ExtendWith(MockitoExtension.class)
class LongVoteCastReturnCodeShareServiceTest {

	@Mock(answer = Answers.RETURNS_DEEP_STUBS)
	private VerificationCardService verificationCardService;
	@Mock
	private ElectionEventContextService electionEventContextService;
	@Mock
	private BallotBoxService ballotBoxService;
	@InjectMocks
	private LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService;

	@Nested
	class validateConfirmationIsAllowed {
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static final String ANY_ID = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		private static final int GRACE_PERIOD = 3600;
		private BallotBoxEntity ballotBoxEntity;
		private LocalDateTime electionStartTime;
		private LocalDateTime electionEndTime;
		private LocalDateTime currentTime;

		@BeforeEach
		void setUp() {
			currentTime = LocalDateTimeUtils.now();
			electionStartTime = currentTime.minusSeconds(GRACE_PERIOD);
			electionEndTime = currentTime.plusSeconds(GRACE_PERIOD);
			ballotBoxEntity = mock(BallotBoxEntity.class);

			when(electionEventContextService.getElectionEventStartTime(anyString())).thenReturn(electionStartTime);
			when(electionEventContextService.getElectionEventFinishTime(anyString())).thenReturn(electionEndTime);
			when(ballotBoxService.getBallotBoxByVerificationCardSetId(anyString())).thenReturn(ballotBoxEntity);

			final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity.Builder()
					.setVerificationCardSetId(ANY_ID)
					.setVerificationCardSetAlias("vcs_alias")
					.setVerificationCardSetDescription("vcs_description")
					.setDomainsOfInfluence(ImmutableList.of("domain_of_influence"))
					.setElectionEventEntity(new ElectionEventEntity())
					.build();
			when(verificationCardService.getVerificationCardEntity(anyString()).getVerificationCardSetEntity()).thenReturn(verificationCardSetEntity);
		}

		@Test
		@DisplayName("Voting at the start of the election event works.")
		void votingAtTheBeginOfElectionWorks() {
			when(ballotBoxEntity.isMixed()).thenReturn(false);
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);

			assertDoesNotThrow(() -> longVoteCastReturnCodesShareService.validateConfirmationIsAllowed(ANY_ID, ANY_ID, () -> electionStartTime));
		}

		@Test
		@DisplayName("Voting at the end of the election event works.")
		void votingAtTheEndOfElectionWorks() {
			when(ballotBoxEntity.isMixed()).thenReturn(false);
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);

			assertDoesNotThrow(() -> longVoteCastReturnCodesShareService.validateConfirmationIsAllowed(ANY_ID, ANY_ID, () -> electionEndTime));
		}

		@Test
		@DisplayName("Voting before the election event fails.")
		void votingBeforeElectionFails() {
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ANY_ID);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> longVoteCastReturnCodesShareService.validateConfirmationIsAllowed(ANY_ID, ANY_ID, () -> electionStartTime.minusSeconds(1)));

			final String errorMessage = String.format(
					"Impossible to confirm vote before or after the dedicated time. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s, startTime: %s, finishTime: %s, gracePeriod: %s]",
					ANY_ID, ANY_ID, ANY_ID, electionStartTime, electionEndTime, GRACE_PERIOD);
			assertEquals(errorMessage, Throwables.getRootCause(illegalStateException).getMessage());
		}

		@Test
		@DisplayName("Voting after the election event period fails.")
		void votingAfterElectionFails() {
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ANY_ID);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> longVoteCastReturnCodesShareService.validateConfirmationIsAllowed(ANY_ID, ANY_ID,
							() -> electionEndTime.plusSeconds(GRACE_PERIOD).plusSeconds(1)));

			final String errorMessage = String.format(
					"Impossible to confirm vote before or after the dedicated time. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s, startTime: %s, finishTime: %s, gracePeriod: %s]",
					ANY_ID, ANY_ID, ANY_ID, electionStartTime, electionEndTime, GRACE_PERIOD);
			assertEquals(errorMessage, Throwables.getRootCause(illegalStateException).getMessage());
		}

		@Test
		@DisplayName("Voting in a mixed ballot box fails.")
		void votingInMixedBallotBoxFails() {
			when(ballotBoxEntity.isMixed()).thenReturn(true);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ANY_ID);

			final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
					() -> longVoteCastReturnCodesShareService.validateConfirmationIsAllowed(ANY_ID, ANY_ID, () -> currentTime));

			final String errorMessage = String.format(
					"Impossible to confirm vote in an already mixed ballot box. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s]",
					ANY_ID, ANY_ID, ANY_ID);
			assertEquals(errorMessage, Throwables.getRootCause(illegalStateException).getMessage());
		}
	}
}
