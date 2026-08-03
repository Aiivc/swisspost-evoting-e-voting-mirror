/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.SignatureException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponent.process.LVCCAllowListEntryService;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetService;
import ch.post.it.evoting.controlcomponent.protocol.tally.disputeresolver.UpdateConfirmedVotingCardsService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.tally.disputeresolver.DisputeResolverResolvedConfirmedVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("DisputeResolverUpdateService")
class DisputeResolverUpdateServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@SuppressWarnings("unchecked")
	private static final SignatureKeystore<Alias> signatureKeystoreService = mock(SignatureKeystore.class);
	private static DisputeResolverValidationService disputeResolverValidationService;
	private static VerificationCardSetService verificationCardSetService;
	private static LVCCAllowListEntryService lvccAllowListEntryService;
	private static UpdateConfirmedVotingCardsService updateConfirmedVotingCardsService;
	private static DisputeResolverMixnetInitialCiphertextsService disputeResolverMixnetInitialCiphertextsService;
	private static DisputeResolverResolvedConfirmedVotesPayload payload;
	private static DisputeResolverUpdateService service;

	private String electionEventId;

	@BeforeAll
	static void setUpAll() {
		disputeResolverValidationService = mock(DisputeResolverValidationService.class);
		verificationCardSetService = mock(VerificationCardSetService.class);
		lvccAllowListEntryService = mock(LVCCAllowListEntryService.class);
		updateConfirmedVotingCardsService = mock(UpdateConfirmedVotingCardsService.class);
		disputeResolverMixnetInitialCiphertextsService = mock(DisputeResolverMixnetInitialCiphertextsService.class);
		payload = mock(DisputeResolverResolvedConfirmedVotesPayload.class);
		service = new DisputeResolverUpdateService(signatureKeystoreService, disputeResolverValidationService, verificationCardSetService,
				lvccAllowListEntryService, updateConfirmedVotingCardsService, disputeResolverMixnetInitialCiphertextsService);
	}

	@Nested
	@DisplayName("update with")
	class UpdateTest {

		@BeforeEach
		void setUp() {
			reset(signatureKeystoreService, disputeResolverValidationService, verificationCardSetService, lvccAllowListEntryService,
					updateConfirmedVotingCardsService, disputeResolverMixnetInitialCiphertextsService, payload);
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> service.update(electionEventId, null));

			verifyNoTallyStateDeletion();
		}

		@Test
		@DisplayName("an invalid election event id throws a FailedValidationException")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class, () -> service.update("not-a-uuid", payload));

			verifyNoTallyStateDeletion();
		}

		@Test
		@DisplayName("a mismatched payload election event id throws an IllegalArgumentException")
		void electionEventIdMismatchThrows() {
			when(payload.getElectionEventId()).thenReturn(electionEventId);

			final String differentElectionEventId = uuidGenerator.generate();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> service.update(differentElectionEventId, payload));

			assertEquals("The dispute resolver resolved confirmed votes payload does not correspond to the given election event id.",
					exception.getMessage());
			verifyNoTallyStateDeletion();
		}

		@Test
		@DisplayName("an invalid payload signature throws an InvalidPayloadSignatureException")
		void invalidSignatureThrows() throws SignatureException {
			when(payload.getElectionEventId()).thenReturn(electionEventId);
			when(payload.getSignature()).thenReturn(new CryptoPrimitivesSignature(ImmutableByteArray.EMPTY));
			when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(false);

			assertThrows(InvalidPayloadSignatureException.class, () -> service.update(electionEventId, payload));

			verifyNoTallyStateDeletion();
		}

		@Test
		@DisplayName("a SignatureException during verification throws an IllegalStateException")
		void signatureVerificationExceptionThrows() throws SignatureException {
			when(payload.getElectionEventId()).thenReturn(electionEventId);
			when(payload.getSignature()).thenReturn(new CryptoPrimitivesSignature(ImmutableByteArray.EMPTY));
			doThrow(new SignatureException("corrupted")).when(signatureKeystoreService).verifySignature(any(), any(), any(), any());

			final IllegalStateException exception = assertThrows(IllegalStateException.class, () -> service.update(electionEventId, payload));

			assertEquals(String.format("Unable to verify signature. [electionEventId: %s]", electionEventId), exception.getMessage());
			verifyNoTallyStateDeletion();
		}

		@Test
		@DisplayName("a failed updateConfirmedVotingCards throws an IllegalStateException")
		void updateConfirmedVotingCardsFailureThrows() throws SignatureException {
			when(payload.getElectionEventId()).thenReturn(electionEventId);
			when(payload.getSignature()).thenReturn(new CryptoPrimitivesSignature(ImmutableByteArray.EMPTY));
			when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);
			when(verificationCardSetService.findAllByElectionEventId(electionEventId)).thenReturn(ImmutableList.of());
			when(updateConfirmedVotingCardsService.updateConfirmedVotingCards(any(), any(), any())).thenReturn(false);

			final IllegalStateException exception = assertThrows(IllegalStateException.class, () -> service.update(electionEventId, payload));

			assertEquals(String.format("The list of confirmed votes' update failed. [electionEventId: %s]", electionEventId), exception.getMessage());
			verifyNoTallyStateDeletion();
		}

		private void verifyNoTallyStateDeletion() {
			verify(disputeResolverMixnetInitialCiphertextsService, never()).deleteByElectionEventIdAndVerificationCardSetIds(any(), any());
		}
	}
}
