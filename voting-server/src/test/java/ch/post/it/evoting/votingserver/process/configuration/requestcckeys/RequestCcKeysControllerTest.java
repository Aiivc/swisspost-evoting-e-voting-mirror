/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.requestcckeys;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceContext;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceService;
import ch.post.it.evoting.votingserver.process.ElectionEventContextService;
import ch.post.it.evoting.votingserver.process.ElectionEventService;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;

@DisplayName("RequestCcKeysController")
class RequestCcKeysControllerTest {

	private static ElectionEventContextPayload electionEventContextPayload;
	private static String electionEventId;

	private static RequestCcKeysService requestCcKeysService;
	private static ElectionEventContextService electionEventContextService;
	private static ElectionEventService electionEventService;
	private static ElectionEventStateService electionEventStateService;
	private static IdempotenceService<IdempotenceContext> idempotenceService;
	private static RequestCcKeysController requestCcKeysController;

	@BeforeAll
	@SuppressWarnings("unchecked")
	static void setUpAll() {
		electionEventContextPayload = new ElectionEventContextPayloadGenerator().generate();
		electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();

		requestCcKeysService = mock(RequestCcKeysService.class);
		electionEventContextService = mock(ElectionEventContextService.class);
		electionEventService = mock(ElectionEventService.class);
		electionEventStateService = mock(ElectionEventStateService.class);
		idempotenceService = mock(IdempotenceService.class);
		requestCcKeysController = new RequestCcKeysController(requestCcKeysService, electionEventContextService, electionEventService,
				electionEventStateService, idempotenceService);
	}

	@Nested
	@DisplayName("requestCcKeys with")
	class RequestCcKeysTest {

		@BeforeEach
		void setUp() {
			reset(requestCcKeysService, electionEventContextService, electionEventService, electionEventStateService, idempotenceService);
		}

		@Test
		@DisplayName("an election event whose setup is over is refused without requesting any key")
		void configuredIsRefused() {
			when(electionEventService.exists(electionEventId)).thenReturn(true);
			doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
					.checkInSetupPhase(electionEventId);

			assertThrows(IllegalStateException.class, () -> requestCcKeysController.requestCcKeys(electionEventId, electionEventContextPayload));

			verifyNoInteractions(requestCcKeysService);
			verifyNoInteractions(idempotenceService);
		}

		@Test
		@DisplayName("an election event in the setup phase is accepted")
		void setupPhaseIsAccepted() {
			when(electionEventService.exists(electionEventId)).thenReturn(true);
			when(requestCcKeysService.onRequest(any())).thenReturn("correlationId");

			requestCcKeysController.requestCcKeys(electionEventId, electionEventContextPayload);

			verify(electionEventStateService).checkInSetupPhase(electionEventId);
		}

		@Test
		@DisplayName("an election event that does not exist yet is let through so that it can be created")
		void unknownElectionEventIsAccepted() {
			when(electionEventService.exists(electionEventId)).thenReturn(false);
			when(requestCcKeysService.onRequest(any())).thenReturn("correlationId");

			requestCcKeysController.requestCcKeys(electionEventId, electionEventContextPayload);

			verifyNoInteractions(electionEventStateService);
		}
	}
}
