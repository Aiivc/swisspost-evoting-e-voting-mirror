/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponent.commandmessaging.CommandId;
import ch.post.it.evoting.controlcomponent.commandmessaging.Context;
import ch.post.it.evoting.controlcomponent.process.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.process.BallotBoxService;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixnetInitialCiphertextsEntity;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixnetInitialCiphertextsRepository;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("DisputeResolverMixnetInitialCiphertextsService")
class DisputeResolverMixnetInitialCiphertextsServiceTest {

	private static final int NODE_ID = 1;
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static BallotBoxService ballotBoxService;
	private static DisputeResolverCommandService disputeResolverCommandService;
	private static MixnetInitialCiphertextsRepository mixnetInitialCiphertextsRepository;
	private static BallotBoxEntity ballotBoxEntity;
	private static MixnetInitialCiphertextsEntity mixnetInitialCiphertextsEntity;
	private static DisputeResolverMixnetInitialCiphertextsService service;

	private String electionEventId;
	private String verificationCardSetId;
	private String ballotBoxId;

	@BeforeAll
	static void setUpAll() {
		ballotBoxService = mock(BallotBoxService.class);
		disputeResolverCommandService = mock(DisputeResolverCommandService.class);
		mixnetInitialCiphertextsRepository = mock(MixnetInitialCiphertextsRepository.class);
		ballotBoxEntity = mock(BallotBoxEntity.class);
		mixnetInitialCiphertextsEntity = mock(MixnetInitialCiphertextsEntity.class);
		service = new DisputeResolverMixnetInitialCiphertextsService(NODE_ID, ballotBoxService, disputeResolverCommandService,
				mixnetInitialCiphertextsRepository);
	}

	@Nested
	@DisplayName("deleteByElectionEventIdAndVerificationCardSetIds with")
	class DeleteByElectionEventIdAndVerificationCardSetIdsTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxService, disputeResolverCommandService, mixnetInitialCiphertextsRepository, ballotBoxEntity,
					mixnetInitialCiphertextsEntity);
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId);

			assertThrows(NullPointerException.class,
					() -> service.deleteByElectionEventIdAndVerificationCardSetIds(null, verificationCardSetIds));
			assertThrows(NullPointerException.class,
					() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid electionEventId throws a FailedValidationException and does not proceed further")
		void invalidElectionEventIdThrows() {
			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId);

			assertThrows(FailedValidationException.class,
					() -> service.deleteByElectionEventIdAndVerificationCardSetIds("not-a-uuid", verificationCardSetIds));

			verify(disputeResolverCommandService, never()).deleteSemanticallyIdenticalCommand(any());
			verify(mixnetInitialCiphertextsRepository, never()).deleteAll(any(Iterable.class));
		}

		@Test
		@DisplayName("an invalid verificationCardSetId throws a FailedValidationException")
		void invalidVerificationCardSetIdThrows() {
			final ImmutableList<String> verificationCardSetIds = ImmutableList.of("not-a-uuid");

			assertThrows(FailedValidationException.class,
					() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, verificationCardSetIds));
		}

		@Test
		@DisplayName("duplicate verificationCardSetIds throw an IllegalArgumentException")
		void duplicateVerificationCardSetIdsThrows() {
			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId, verificationCardSetId);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, verificationCardSetIds));

			assertEquals(String.format("The verification card set id list must not have duplicates. [verificationCardSetIds : %s]",
					String.join(",", verificationCardSetIds)), exception.getMessage());
		}

		@Test
		@DisplayName("valid parameters delete exactly-once command and mixnet row for the ballot box")
		void deletesCommandAndRow() {
			when(ballotBoxService.getBallotBoxByVerificationCardSetId(verificationCardSetId)).thenReturn(ballotBoxEntity);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ballotBoxId);
			when(mixnetInitialCiphertextsRepository.findAllById(ImmutableList.of(ballotBoxId))).thenReturn(List.of(mixnetInitialCiphertextsEntity));
			when(disputeResolverCommandService.deleteSemanticallyIdenticalCommand(any())).thenReturn(true);

			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId);

			assertDoesNotThrow(() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, verificationCardSetIds));

			final CommandId expectedCommandId = CommandId.builder()
					.contextId(String.join("-", electionEventId, ballotBoxId))
					.context(Context.MIXING_TALLY_GET_MIXNET_INITIAL_CIPHERTEXTS.toString())
					.nodeId(NODE_ID)
					.build();
			verify(disputeResolverCommandService).deleteSemanticallyIdenticalCommand(expectedCommandId);
			verify(mixnetInitialCiphertextsRepository).deleteAll(ImmutableList.of(mixnetInitialCiphertextsEntity));
		}

		@Test
		@DisplayName("multiple verification card sets delete commands and rows for each")
		void deletesCommandsAndRowsForMultipleVerificationCardSets() {
			final String vcsId2 = uuidGenerator.generate();
			final String bbId2 = uuidGenerator.generate();
			final BallotBoxEntity ballotBoxEntity2 = mock(BallotBoxEntity.class);
			final MixnetInitialCiphertextsEntity mixnetEntity2 = mock(MixnetInitialCiphertextsEntity.class);

			when(ballotBoxService.getBallotBoxByVerificationCardSetId(verificationCardSetId)).thenReturn(ballotBoxEntity);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ballotBoxId);
			when(ballotBoxService.getBallotBoxByVerificationCardSetId(vcsId2)).thenReturn(ballotBoxEntity2);
			when(ballotBoxEntity2.getBallotBoxId()).thenReturn(bbId2);
			when(mixnetInitialCiphertextsRepository.findAllById(ImmutableList.of(ballotBoxId, bbId2)))
					.thenReturn(List.of(mixnetInitialCiphertextsEntity, mixnetEntity2));
			when(disputeResolverCommandService.deleteSemanticallyIdenticalCommand(any())).thenReturn(true);

			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId, vcsId2);

			assertDoesNotThrow(() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, verificationCardSetIds));

			verify(disputeResolverCommandService, times(2)).deleteSemanticallyIdenticalCommand(any());
			verify(mixnetInitialCiphertextsRepository).deleteAll(ImmutableList.of(mixnetInitialCiphertextsEntity, mixnetEntity2));
		}

		@Test
		@DisplayName("an already mixed ballot box is skipped and neither its command nor its mixnet row are deleted")
		void skipsAlreadyMixedBallotBox() {
			when(ballotBoxService.getBallotBoxByVerificationCardSetId(verificationCardSetId)).thenReturn(ballotBoxEntity);
			when(ballotBoxEntity.isMixed()).thenReturn(true);

			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId);

			assertDoesNotThrow(() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, verificationCardSetIds));

			verify(disputeResolverCommandService, never()).deleteSemanticallyIdenticalCommand(any());
			verify(mixnetInitialCiphertextsRepository, never()).deleteAll(any(Iterable.class));
		}

		@Test
		@DisplayName("a mismatch between mixnet row count and ballot box count throws an IllegalStateException")
		void mixnetRowCountMismatchThrows() {
			when(ballotBoxService.getBallotBoxByVerificationCardSetId(verificationCardSetId)).thenReturn(ballotBoxEntity);
			when(ballotBoxEntity.getBallotBoxId()).thenReturn(ballotBoxId);
			when(mixnetInitialCiphertextsRepository.findAllById(ImmutableList.of(ballotBoxId))).thenReturn(List.of());
			when(disputeResolverCommandService.deleteSemanticallyIdenticalCommand(any())).thenReturn(true);

			final ImmutableList<String> verificationCardSetIds = ImmutableList.of(verificationCardSetId);

			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> service.deleteByElectionEventIdAndVerificationCardSetIds(electionEventId, verificationCardSetIds));

			assertEquals(
					"There must be exactly one mix net initial ciphertexts entity for each deleted command. [mixnetInitialCiphertextsEntitiesSize: 0, deletedCommands: 1]",
					exception.getMessage());
		}
	}
}
