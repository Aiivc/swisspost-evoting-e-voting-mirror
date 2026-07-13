/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import com.google.common.base.Throwables;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.controlcomponent.process.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.process.BallotBoxService;
import ch.post.it.evoting.controlcomponent.process.ElectionEventContextService;
import ch.post.it.evoting.controlcomponent.process.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardService;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetEntity;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;

@DisplayName("LVCCShareService")
@ExtendWith(MockitoExtension.class)
class LVCCShareServiceTest extends TestGroupSetup {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Mock(answer = Answers.RETURNS_DEEP_STUBS)
	private VerificationCardService verificationCardService;

	@Mock
	private ElectionEventContextService electionEventContextService;

	@Mock
	private BallotBoxService ballotBoxService;

	@Mock
	private LVCCShareRepository lvccShareRepository;

	@InjectMocks
	private LVCCShareService lvccShareService;

	@Nested
	@DisplayName("getHashedLongVoteCastReturnCodeShare with")
	class GetHashedLongVoteCastReturnCodeShare {

		private int nodeId;
		private String verificationCardId;
		private ConfirmationKey confirmationKey;

		@BeforeEach
		void setUp() {
			final String electionEventId = uuidGenerator.generate();
			final String verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
			final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
			final GqElement element = gqGroupGenerator.genMember();
			confirmationKey = new ConfirmationKey(contextIds, element);
			nodeId = 1;
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> lvccShareService.getHashedLongVoteCastReturnCodeShare(null, nodeId));
		}

		@Test
		@DisplayName("invalid node id throws IllegalArgumentException")
		void invalidNodeId() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> lvccShareService.getHashedLongVoteCastReturnCodeShare(confirmationKey, 0));
			assertEquals("The node id must be part of the known node ids. [nodeId: 0]", exception.getMessage());
		}

		@Test
		@DisplayName("no share found throws IllegalStateException")
		void noShareFound() {
			when(lvccShareRepository.findAllByVerificationCardIdAndConfirmationKey(anyString(), anyString())).thenReturn(List.of());

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> lvccShareService.getHashedLongVoteCastReturnCodeShare(confirmationKey, nodeId));
			final String errorMessage = String.format("Long Vote Cast Return Codes Share not found. [verificationCardId: %s]", verificationCardId);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("multiple shares with different values throws IllegalStateException")
		void differentShares() {
			final LVCCShareEntity entity1 = new LVCCShareEntity(new VerificationCardEntity(),
					new ImmutableByteArray(new byte[] { 1 }), "hash1", "ck", 0);
			final LVCCShareEntity entity2 = new LVCCShareEntity(new VerificationCardEntity(),
					new ImmutableByteArray(new byte[] { 2 }), "hash2", "ck", 1);

			when(lvccShareRepository.findAllByVerificationCardIdAndConfirmationKey(anyString(), anyString()))
					.thenReturn(List.of(entity1, entity2));

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> lvccShareService.getHashedLongVoteCastReturnCodeShare(confirmationKey, nodeId));
			final String errorMessage = String.format("All long Vote Cast Return Code shares must be the same. [contextIds: %s]",
					confirmationKey.contextIds());
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("single share returns hashed value")
		void singleShare() {
			final String expectedHash = uuidGenerator.generate();
			final LVCCShareEntity entity = new LVCCShareEntity(new VerificationCardEntity(),
					new ImmutableByteArray(new byte[] { 1 }), expectedHash, "ck", 0);

			when(lvccShareRepository.findAllByVerificationCardIdAndConfirmationKey(anyString(), anyString()))
					.thenReturn(List.of(entity));

			final String result = lvccShareService.getHashedLongVoteCastReturnCodeShare(confirmationKey, nodeId);
			assertEquals(expectedHash, result);
		}

		@Test
		@DisplayName("multiple shares with same value returns first hashed value")
		void multipleSameShares() {
			final ImmutableByteArray sameShare = new ImmutableByteArray(new byte[] { 1, 2, 3 });
			final String firstHash = uuidGenerator.generate();
			final String secondHash = uuidGenerator.generate();
			final LVCCShareEntity entity1 = new LVCCShareEntity(new VerificationCardEntity(),
					sameShare, firstHash, "ck", 0);
			final LVCCShareEntity entity2 = new LVCCShareEntity(new VerificationCardEntity(),
					sameShare, secondHash, "ck", 1);

			when(lvccShareRepository.findAllByVerificationCardIdAndConfirmationKey(anyString(), anyString()))
					.thenReturn(List.of(entity1, entity2));

			final String result = lvccShareService.getHashedLongVoteCastReturnCodeShare(confirmationKey, nodeId);
			assertEquals(firstHash, result);
		}
	}

	@Nested
	@DisplayName("validateConfirmationIsAllowed with")
	class ValidateConfirmationIsAllowed {

		private static final int GRACE_PERIOD = 3600;

		private String electionEventId;
		private String verificationCardId;
		private String ballotBoxId;
		private BallotBoxEntity ballotBoxEntity;
		private LocalDateTime electionStartTime;
		private LocalDateTime electionEndTime;
		private LocalDateTime currentTime;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
			final String verificationCardSetId = uuidGenerator.generate();

			currentTime = LocalDateTimeUtils.now();
			electionStartTime = currentTime.minusSeconds(GRACE_PERIOD);
			electionEndTime = currentTime.plusSeconds(GRACE_PERIOD);
			ballotBoxEntity = mock(BallotBoxEntity.class);

			when(electionEventContextService.getElectionEventStartTime(anyString())).thenReturn(electionStartTime);
			when(electionEventContextService.getElectionEventFinishTime(anyString())).thenReturn(electionEndTime);
			when(ballotBoxService.getBallotBoxByVerificationCardSetId(anyString())).thenReturn(ballotBoxEntity);

			final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity.Builder()
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardSetAlias("vcs_alias")
					.setVerificationCardSetDescription("vcs_description")
					.setElectoralModelContext(ElectionEventContextPayloadGenerator.generateElectoralModelContext())
					.setElectionEventEntity(new ElectionEventEntity())
					.build();
			when(verificationCardService.getVerificationCardEntity(anyString()).getVerificationCardSetEntity()).thenReturn(verificationCardSetEntity);
		}

		@Test
		@DisplayName("voting at the start of the election event does not throw")
		void votingAtStartOfElection() {
			when(ballotBoxEntity.isMixed()).thenReturn(false);
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);

			assertDoesNotThrow(() -> lvccShareService.validateConfirmationIsAllowed(electionEventId, verificationCardId, () -> electionStartTime));
		}

		@Test
		@DisplayName("voting at the end of the election event does not throw")
		void votingAtEndOfElection() {
			when(ballotBoxEntity.isMixed()).thenReturn(false);
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);

			assertDoesNotThrow(() -> lvccShareService.validateConfirmationIsAllowed(electionEventId, verificationCardId, () -> electionEndTime));
		}

		@Test
		@DisplayName("voting before the election event throws IllegalStateException")
		void votingBeforeElection() {
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ballotBoxId);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> lvccShareService.validateConfirmationIsAllowed(electionEventId, verificationCardId,
							() -> electionStartTime.minusSeconds(1)));

			final String errorMessage = String.format(
					"Impossible to confirm vote before or after the dedicated time. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s, startTime: %s, finishTime: %s, gracePeriod: %s]",
					electionEventId, ballotBoxId, verificationCardId, electionStartTime, electionEndTime, GRACE_PERIOD);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("voting after the election event throws IllegalStateException")
		void votingAfterElection() {
			when(ballotBoxEntity.getGracePeriod()).thenReturn(GRACE_PERIOD);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ballotBoxId);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> lvccShareService.validateConfirmationIsAllowed(electionEventId, verificationCardId,
							() -> electionEndTime.plusSeconds(GRACE_PERIOD).plusSeconds(1)));

			final String errorMessage = String.format(
					"Impossible to confirm vote before or after the dedicated time. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s, startTime: %s, finishTime: %s, gracePeriod: %s]",
					electionEventId, ballotBoxId, verificationCardId, electionStartTime, electionEndTime, GRACE_PERIOD);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("voting in a mixed ballot box throws IllegalStateException")
		void votingInMixedBallotBox() {
			when(ballotBoxEntity.isMixed()).thenReturn(true);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ballotBoxId);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> lvccShareService.validateConfirmationIsAllowed(electionEventId, verificationCardId, () -> currentTime));

			final String errorMessage = String.format(
					"Impossible to confirm vote in an already mixed ballot box. [electionEventId: %s, ballotBoxId: %s, verificationCardId: %s]",
					electionEventId, ballotBoxId, verificationCardId);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}
	}
}
