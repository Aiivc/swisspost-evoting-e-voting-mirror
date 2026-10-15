/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.compute;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;

import ch.post.it.evoting.domain.configuration.setupvoting.ComputingStatus;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;

@DisplayName("ComputeEncryptedLongReturnCodeSharesController")
class ComputeEncryptedLongReturnCodeSharesControllerTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static ComputeEncryptedLongReturnCodeSharesService computeEncryptedLongReturnCodeSharesService;
	private static ElectionEventStateService electionEventStateService;
	private static ComputeEncryptedLongReturnCodeSharesController computeEncryptedLongReturnCodeSharesController;

	@BeforeAll
	static void setUpAll() {
		computeEncryptedLongReturnCodeSharesService = mock(ComputeEncryptedLongReturnCodeSharesService.class);
		electionEventStateService = mock(ElectionEventStateService.class);
		computeEncryptedLongReturnCodeSharesController = new ComputeEncryptedLongReturnCodeSharesController(
				computeEncryptedLongReturnCodeSharesService, electionEventStateService);
	}

	@Nested
	@DisplayName("compute with")
	class ComputeTest {

		private String electionEventId;
		private String verificationCardSetId;

		@BeforeEach
		void setUp() {
			reset(computeEncryptedLongReturnCodeSharesService, electionEventStateService);

			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("an election event in the setup phase is accepted")
		void computeInSetupPhaseIsAccepted() {
			assertDoesNotThrow(() -> computeEncryptedLongReturnCodeSharesController.compute(electionEventId, verificationCardSetId,
					Flux.<SetupComponentVerificationDataPayload>empty()));

			verify(electionEventStateService).checkInSetupPhase(electionEventId);
		}

		@Test
		@DisplayName("an election event whose setup is over is refused without computing")
		void computeWhenConfiguredIsRefused() {
			doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
					.checkInSetupPhase(electionEventId);

			final Flux<SetupComponentVerificationDataPayload> setupComponentVerificationDataPayloads = Flux.empty();

			assertThrows(IllegalStateException.class, () -> computeEncryptedLongReturnCodeSharesController.compute(electionEventId,
					verificationCardSetId, setupComponentVerificationDataPayloads));

			verifyNoInteractions(computeEncryptedLongReturnCodeSharesService);
		}
	}

	@Nested
	@DisplayName("getComputingStatus with")
	class GetComputingStatusTest {

		private String electionEventId;
		private String verificationCardSetId;

		@BeforeEach
		void setUp() {
			reset(computeEncryptedLongReturnCodeSharesService, electionEventStateService);

			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("an election event in the setup phase is accepted")
		void getComputingStatusInSetupPhaseIsAccepted() {
			when(computeEncryptedLongReturnCodeSharesService.getComputingStatus(electionEventId, verificationCardSetId, 1))
					.thenReturn(ComputingStatus.COMPUTED);

			assertDoesNotThrow(
					() -> computeEncryptedLongReturnCodeSharesController.getComputingStatus(electionEventId, verificationCardSetId, 1));

			verify(electionEventStateService).checkInSetupPhase(electionEventId);
		}

		@Test
		@DisplayName("an election event whose setup is over is refused without reading the status")
		void getComputingStatusWhenConfiguredIsRefused() {
			doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
					.checkInSetupPhase(electionEventId);

			assertThrows(IllegalStateException.class,
					() -> computeEncryptedLongReturnCodeSharesController.getComputingStatus(electionEventId, verificationCardSetId, 1));

			verify(computeEncryptedLongReturnCodeSharesService, never()).getComputingStatus(electionEventId, verificationCardSetId, 1);
		}
	}
}
