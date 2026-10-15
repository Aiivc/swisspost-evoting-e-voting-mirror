/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.upload;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.internal.hashing.HashService;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.SetupComponentPublicKeysPayloadGenerator;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceContext;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceService;
import ch.post.it.evoting.votingserver.idempotence.IdempotentExecutionRepository;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;
import ch.post.it.evoting.votingserver.process.SetupComponentPublicKeysService;

@DisplayName("UploadSetupComponentPublicKeysController")
class UploadSetupComponentPublicKeysControllerTest {

	private static final SetupComponentPublicKeysService SETUP_COMPONENT_PUBLIC_KEYS_SERVICE = mock(SetupComponentPublicKeysService.class);
	private static final ElectionEventStateService ELECTION_EVENT_STATE_SERVICE = mock(ElectionEventStateService.class);
	private static final IdempotentExecutionRepository IDEMPOTENT_EXECUTION_REPOSITORY = mock(IdempotentExecutionRepository.class);
	private static final IdempotenceService<IdempotenceContext> IDEMPOTENCE_SERVICE = new IdempotenceService<>(HashService.getInstance(),
			IDEMPOTENT_EXECUTION_REPOSITORY
	);
	private static SetupComponentPublicKeysPayload setupComponentPublicKeysPayload;
	private static String electionEventId;
	private static UploadSetupComponentPublicKeysController uploadSetupComponentPublicKeysController;

	@BeforeAll
	static void setUpAll() {
		final SetupComponentPublicKeysPayloadGenerator setupComponentPublicKeysPayloadGenerator = new SetupComponentPublicKeysPayloadGenerator();
		setupComponentPublicKeysPayload = setupComponentPublicKeysPayloadGenerator.generate();

		uploadSetupComponentPublicKeysController = new UploadSetupComponentPublicKeysController(IDEMPOTENCE_SERVICE,
				SETUP_COMPONENT_PUBLIC_KEYS_SERVICE, ELECTION_EVENT_STATE_SERVICE);

		electionEventId = setupComponentPublicKeysPayload.getElectionEventId();
	}

	@AfterEach
	void tearDown() {
		reset(ELECTION_EVENT_STATE_SERVICE);
	}

	@Test
	@DisplayName("save setup component public keys with valid parameters")
	void saveSetupComponentPublicKeysHappyPath() {
		when(IDEMPOTENT_EXECUTION_REPOSITORY.existsById(any())).thenReturn(false);
		when(IDEMPOTENT_EXECUTION_REPOSITORY.save(any())).thenReturn(null);

		uploadSetupComponentPublicKeysController.upload(electionEventId, setupComponentPublicKeysPayload);

		verify(SETUP_COMPONENT_PUBLIC_KEYS_SERVICE, times(1)).save(any());
	}

	@Test
	@DisplayName("save setup component public keys outside the setup phase is refused before any processing")
	void saveSetupComponentPublicKeysOutsideSetupPhaseThrows() {
		reset(SETUP_COMPONENT_PUBLIC_KEYS_SERVICE);
		doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(ELECTION_EVENT_STATE_SERVICE)
				.checkInSetupPhase(electionEventId);

		assertThrows(IllegalStateException.class,
				() -> uploadSetupComponentPublicKeysController.upload(electionEventId, setupComponentPublicKeysPayload));

		verify(SETUP_COMPONENT_PUBLIC_KEYS_SERVICE, never()).verifyPayloadSignature(any());
		verify(SETUP_COMPONENT_PUBLIC_KEYS_SERVICE, never()).save(any());
	}

}
