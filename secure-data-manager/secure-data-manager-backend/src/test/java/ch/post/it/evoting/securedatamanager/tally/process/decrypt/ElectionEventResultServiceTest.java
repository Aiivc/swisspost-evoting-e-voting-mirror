/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.decrypt;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.direct.trust.SignatureKeystoreFactory;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.tally.ElectionEventResultUtils;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.KeystoreRepository;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.tally.process.ElectionEventContextPayloadSignatureService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;

@DisplayName("ElectionEventResultService")
class ElectionEventResultServiceTest {

	private static final String INVALID_ID = "invalidId";
	private static final String TAMPERED_TENANT_ID = "zz";
	private static final String NULL_SIGNATURE_MESSAGE = "The signature of the election event context payload is null. [electionEventId: %s]";
	private static final String INVALID_SIGNATURE_MESSAGE = "Signature of payload ElectionEventContextPayload is invalid. [electionEventId: %s]";

	private static final BallotBoxService ballotBoxServiceMock = mock(BallotBoxService.class);
	private static final TallyComponentVotesService tallyComponentVotesServiceMock = mock(TallyComponentVotesService.class);
	private static final ElectionEventContextPayloadService electionEventContextPayloadServiceMock = mock(ElectionEventContextPayloadService.class);

	private static Path testFolderPath;
	private static ElectionEventResultService electionEventResultService;

	@BeforeAll
	static void setUpAll() throws URISyntaxException, IOException {
		testFolderPath = Paths.get(Objects.requireNonNull(ElectionEventResultServiceTest.class.getResource("/")).toURI());

		final KeystoreRepository keystoreRepository = new KeystoreRepository(testFolderPath.resolve("local_direct_trust_keystore_sdm_tally.p12"),
				testFolderPath.resolve("local_direct_trust_pw_sdm_tally.txt"), Alias.SDM_TALLY, "direct_trust_keystore_sdm_",
				"direct_trust_pw_sdm_");
		final SignatureKeystore<Alias> signatureKeystore = SignatureKeystoreFactory.createSignatureKeystore(keystoreRepository.getKeyStore(),
				keystoreRepository.getKeystorePassword(), keystoreRepository.getKeystoreAlias());

		electionEventResultService = new ElectionEventResultService(ballotBoxServiceMock, tallyComponentVotesServiceMock,
				electionEventContextPayloadServiceMock, new ElectionEventContextPayloadSignatureService(signatureKeystore));
	}

	@Nested
	@DisplayName("getBallotBoxResult called with")
	class GetBallotBoxResultTest {

		private ElectionEventContextPayload electionEventContextPayload;
		private TallyComponentVotesPayload tallyComponentVotesPayload;
		private String electionEventId;
		private String ballotBoxId;

		@BeforeEach
		void setUp() {
			reset(ballotBoxServiceMock, tallyComponentVotesServiceMock, electionEventContextPayloadServiceMock);

			electionEventContextPayload = DomainJsonMapper.getNewInstance().readValue(
					testFolderPath.resolve(CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD).toFile(), ElectionEventContextPayload.class);
			electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
			ballotBoxId = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().getFirst().getBallotBoxId();
			tallyComponentVotesPayload = DomainJsonMapper.getNewInstance().readValue(
					testFolderPath.resolve(Constants.BALLOT_BOXES).resolve(ballotBoxId).resolve("tallyComponentVotesPayload.json").toFile(),
					TallyComponentVotesPayload.class);

			when(electionEventContextPayloadServiceMock.load(electionEventId)).thenReturn(electionEventContextPayload);
			when(tallyComponentVotesServiceMock.load(electionEventId, ballotBoxId)).thenReturn(tallyComponentVotesPayload);
			when(ballotBoxServiceMock.getBallotBoxStatus(ballotBoxId)).thenReturn(BallotBoxStatus.DECRYPTED);
		}

		@Test
		@DisplayName("a decrypted ballot box with a validly signed context returns the ballot box result")
		void decryptedBallotBox() {
			assertEquals(ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, tallyComponentVotesPayload),
					electionEventResultService.getBallotBoxResult(electionEventId, ballotBoxId));
		}

		@ParameterizedTest
		@EnumSource(value = BallotBoxStatus.class, names = "DECRYPTED", mode = EnumSource.Mode.EXCLUDE)
		@DisplayName("a ballot box that is not decrypted returns null")
		void notDecryptedBallotBox(final BallotBoxStatus status) {
			when(ballotBoxServiceMock.getBallotBoxStatus(ballotBoxId)).thenReturn(status);

			assertNull(electionEventResultService.getBallotBoxResult(electionEventId, ballotBoxId));
		}

		@Test
		@DisplayName("a context whose signed content was altered throws InvalidPayloadSignatureException before loading the votes")
		void alteredSignedContent() {
			final ElectionEventContextPayload tamperedPayload = new ElectionEventContextPayload(electionEventContextPayload.getEncryptionGroup(),
					electionEventContextPayload.getSeed(), electionEventContextPayload.getSmallPrimes(),
					electionEventContextPayload.getElectionEventContext(), TAMPERED_TENANT_ID, electionEventContextPayload.getSignature());
			when(electionEventContextPayloadServiceMock.load(electionEventId)).thenReturn(tamperedPayload);

			final InvalidPayloadSignatureException exception = assertThrowsExactly(InvalidPayloadSignatureException.class,
					() -> electionEventResultService.getBallotBoxResult(electionEventId, ballotBoxId));

			assertEquals(INVALID_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
			verifyNoInteractions(tallyComponentVotesServiceMock, ballotBoxServiceMock);
		}

		@Test
		@DisplayName("an unsigned context throws IllegalStateException before loading the votes")
		void unsignedContext() {
			final ElectionEventContextPayload unsignedPayload = new ElectionEventContextPayload(electionEventContextPayload.getEncryptionGroup(),
					electionEventContextPayload.getSeed(), electionEventContextPayload.getSmallPrimes(),
					electionEventContextPayload.getElectionEventContext(), electionEventContextPayload.getTenantId());
			when(electionEventContextPayloadServiceMock.load(electionEventId)).thenReturn(unsignedPayload);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> electionEventResultService.getBallotBoxResult(electionEventId, ballotBoxId));

			assertEquals(NULL_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
			verifyNoInteractions(tallyComponentVotesServiceMock, ballotBoxServiceMock);
		}

		@Test
		@DisplayName("invalid ids throws FailedValidationException")
		void invalidIds() {
			assertAll(
					() -> assertThrowsExactly(FailedValidationException.class,
							() -> electionEventResultService.getBallotBoxResult(INVALID_ID, ballotBoxId)),
					() -> assertThrowsExactly(FailedValidationException.class,
							() -> electionEventResultService.getBallotBoxResult(electionEventId, INVALID_ID))
			);
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrowsExactly(NullPointerException.class, () -> electionEventResultService.getBallotBoxResult(null, ballotBoxId)),
					() -> assertThrowsExactly(NullPointerException.class, () -> electionEventResultService.getBallotBoxResult(electionEventId, null))
			);
		}
	}
}
