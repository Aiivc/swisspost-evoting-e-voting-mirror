/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.compute;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;

@DisplayName("QueuedComputeChunkIdsController")
class QueuedComputeChunkIdsControllerTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static QueuedComputeChunkIdsService queuedComputeChunkIdsService;
	private static ElectionEventStateService electionEventStateService;
	private static QueuedComputeChunkIdsController queuedComputeChunkIdsController;

	@BeforeAll
	static void setUpAll() {
		queuedComputeChunkIdsService = mock(QueuedComputeChunkIdsService.class);
		electionEventStateService = mock(ElectionEventStateService.class);
		queuedComputeChunkIdsController = new QueuedComputeChunkIdsController(queuedComputeChunkIdsService, electionEventStateService);
	}

	@Nested
	@DisplayName("getQueuedComputeChunkIds with")
	class GetQueuedComputeChunkIdsTest {

		private String electionEventId;
		private String verificationCardSetId;

		@BeforeEach
		void setUp() {
			reset(queuedComputeChunkIdsService, electionEventStateService);

			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("an election event in the setup phase is accepted")
		void setupPhaseIsAccepted() {
			when(queuedComputeChunkIdsService.getQueuedComputeChunkIds(electionEventId, verificationCardSetId)).thenReturn(ImmutableList.of());

			assertDoesNotThrow(() -> queuedComputeChunkIdsController.getQueuedComputeChunkIds(electionEventId, verificationCardSetId));

			verify(electionEventStateService).checkInSetupPhase(electionEventId);
		}

		@Test
		@DisplayName("an election event whose setup is over is refused without reading the queued chunk ids")
		void configuredIsRefused() {
			doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
					.checkInSetupPhase(electionEventId);

			assertThrows(IllegalStateException.class,
					() -> queuedComputeChunkIdsController.getQueuedComputeChunkIds(electionEventId, verificationCardSetId));

			verifyNoInteractions(queuedComputeChunkIdsService);
		}
	}
}
