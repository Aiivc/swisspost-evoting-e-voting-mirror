/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.upload;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceContext;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceService;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;
import ch.post.it.evoting.votingserver.process.SetupComponentVerificationCardKeystoreService;

@DisplayName("UploadSetupComponentVerificationCardKeystoresController calling upload")
class UploadSetupComponentVerificationCardKeystoresControllerTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private SignatureKeystore<Alias> signatureKeystoreService;
	private SetupComponentVerificationCardKeystoreService setupComponentVerificationCardKeystoreService;
	private IdempotenceService<IdempotenceContext> idempotenceService;
	private ElectionEventStateService electionEventStateService;
	private UploadSetupComponentVerificationCardKeystoresController uploadSetupComponentVerificationCardKeystoresController;

	private String electionEventId;
	private String verificationCardSetId;
	private SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		signatureKeystoreService = mock(SignatureKeystore.class);
		setupComponentVerificationCardKeystoreService = mock(SetupComponentVerificationCardKeystoreService.class);
		idempotenceService = mock(IdempotenceService.class);
		electionEventStateService = mock(ElectionEventStateService.class);

		uploadSetupComponentVerificationCardKeystoresController = new UploadSetupComponentVerificationCardKeystoresController(
				signatureKeystoreService, setupComponentVerificationCardKeystoreService, idempotenceService, electionEventStateService);

		electionEventId = uuidGenerator.generate();
		verificationCardSetId = uuidGenerator.generate();

		setupComponentVerificationCardKeystoresPayload = mock(SetupComponentVerificationCardKeystoresPayload.class);
		when(setupComponentVerificationCardKeystoresPayload.getElectionEventId()).thenReturn(electionEventId);
		when(setupComponentVerificationCardKeystoresPayload.getVerificationCardSetId()).thenReturn(verificationCardSetId);
	}

	@Test
	@DisplayName("after the setup phase throws before verifying the signature")
	void afterSetupPhaseThrows() throws Exception {
		final String message = "The election event is not in the setup phase.";
		doThrow(new IllegalStateException(message)).when(electionEventStateService).checkInSetupPhase(electionEventId);

		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> uploadSetupComponentVerificationCardKeystoresController.upload(electionEventId, verificationCardSetId,
						setupComponentVerificationCardKeystoresPayload));

		assertEquals(message, exception.getMessage());
		verify(signatureKeystoreService, never()).verifySignature(any(), any(), any(), any());
		verify(idempotenceService, never()).execute(any(), any(), any(), any());
		verify(setupComponentVerificationCardKeystoreService, never()).save(any());
	}

	@Test
	@DisplayName("during the setup phase passes the guard and reaches the signature verification")
	void duringSetupPhaseReachesSignatureVerification() {
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> uploadSetupComponentVerificationCardKeystoresController.upload(electionEventId, verificationCardSetId,
						setupComponentVerificationCardKeystoresPayload));

		verify(electionEventStateService).checkInSetupPhase(electionEventId);
		assertTrue(exception.getMessage().contains("signature of the setup component verification card keystores payload is null"),
				exception.getMessage());
	}

}
