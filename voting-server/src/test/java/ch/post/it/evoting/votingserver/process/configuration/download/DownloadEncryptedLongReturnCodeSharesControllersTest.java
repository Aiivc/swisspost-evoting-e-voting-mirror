/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.download;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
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
import org.mockito.ArgumentMatchers;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.configuration.setupvoting.DownloadRequestPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.votingserver.multitenancy.RSocketTenantWrapper;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;

@DisplayName("The download endpoints")
class DownloadEncryptedLongReturnCodeSharesControllersTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private static DownloadEncryptedLongReturnCodeSharesService downloadEncryptedLongReturnCodeSharesService;
	private static ElectionEventStateService electionEventStateService;

	@BeforeAll
	static void setUpAll() {
		downloadEncryptedLongReturnCodeSharesService = mock(DownloadEncryptedLongReturnCodeSharesService.class);
		electionEventStateService = mock(ElectionEventStateService.class);
	}

	@Nested
	@DisplayName("exposed over HTTP with")
	class HttpTest {

		private String electionEventId;
		private String verificationCardSetId;
		private DownloadEncryptedLongReturnCodeSharesController downloadEncryptedLongReturnCodeSharesController;

		@BeforeEach
		void setUp() {
			reset(downloadEncryptedLongReturnCodeSharesService, electionEventStateService);

			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			downloadEncryptedLongReturnCodeSharesController = new DownloadEncryptedLongReturnCodeSharesController(
					downloadEncryptedLongReturnCodeSharesService, electionEventStateService);
		}

		@Test
		@DisplayName("an election event in the setup phase is accepted")
		void httpDownloadInSetupPhaseIsAccepted() {
			assertDoesNotThrow(() -> downloadEncryptedLongReturnCodeSharesController.download(electionEventId, verificationCardSetId,
					Flux.<Integer>empty()));

			verify(electionEventStateService).checkInSetupPhase(electionEventId);
		}

		@Test
		@DisplayName("an election event whose setup is over is refused without downloading")
		void httpDownloadWhenConfiguredIsRefused() {
			doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
					.checkInSetupPhase(electionEventId);

			final Flux<Integer> chunkIds = Flux.empty();

			assertThrows(IllegalStateException.class,
					() -> downloadEncryptedLongReturnCodeSharesController.download(electionEventId, verificationCardSetId, chunkIds));

			verifyNoInteractions(downloadEncryptedLongReturnCodeSharesService);
		}
	}

	@Nested
	@DisplayName("exposed over RSocket with")
	class RSocketTest {

		private String electionEventId;
		private String verificationCardSetId;
		private DownloadRequestPayload downloadRequestPayload;
		private RSocketTenantWrapper rSocketTenantWrapper;
		private DownloadEncryptedLongReturnCodeSharesRController downloadEncryptedLongReturnCodeSharesRController;

		@BeforeEach
		void setUp() {
			reset(downloadEncryptedLongReturnCodeSharesService, electionEventStateService);

			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			downloadRequestPayload = new DownloadRequestPayload(electionEventId, verificationCardSetId, ImmutableList.of(0));
			rSocketTenantWrapper = mock(RSocketTenantWrapper.class);
			when(rSocketTenantWrapper.wrapWithTenantContext(ArgumentMatchers.<Flux<ImmutableList<ImmutableByteArray>>>any(), eq(electionEventId)))
					.thenAnswer(invocation -> invocation.getArgument(0));
			downloadEncryptedLongReturnCodeSharesRController = new DownloadEncryptedLongReturnCodeSharesRController(
					downloadEncryptedLongReturnCodeSharesService, rSocketTenantWrapper, electionEventStateService);
		}

		@Test
		@DisplayName("an election event in the setup phase is accepted")
		void rSocketDownloadInSetupPhaseIsAccepted() {
			when(downloadEncryptedLongReturnCodeSharesService.download(electionEventId, verificationCardSetId, 0)).thenReturn(ImmutableList.of());

			assertDoesNotThrow(
					() -> downloadEncryptedLongReturnCodeSharesRController.download(electionEventId, Mono.just(downloadRequestPayload))
							.blockLast());

			verify(electionEventStateService).checkInSetupPhase(electionEventId);
		}

		@Test
		@DisplayName("an election event whose setup is over is refused without downloading")
		void rSocketDownloadWhenConfiguredIsRefused() {
			doThrow(new IllegalStateException("The election event is not in the setup phase.")).when(electionEventStateService)
					.checkInSetupPhase(electionEventId);

			final Flux<ImmutableList<ImmutableByteArray>> download = downloadEncryptedLongReturnCodeSharesRController.download(electionEventId,
					Mono.just(downloadRequestPayload));

			assertThrows(IllegalStateException.class, download::blockLast);

			verifyNoInteractions(downloadEncryptedLongReturnCodeSharesService);
		}
	}
}
