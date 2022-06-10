/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.tally;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.security.SignatureException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.domain.tally.MixDecryptOnlinePayload;
import ch.post.it.evoting.domain.tally.VerifyMixDecHelper;
import ch.post.it.evoting.securedatamanager.services.application.service.BallotBoxService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.MessageBrokerOrchestratorClient;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith({ MockitoExtension.class, SystemStubsExtension.class })
@DisplayName("Use MixDecryptOnlineService to ")
class MixDecryptOnlineServiceTest extends TestGroupSetup {

	private final String electionEventId = "426b2de832ac4cf384af0f68bb2b5d20";
	private final String ballotId = "0fca7e83f8cf41acb2a48b67b2e37a71";
	private final String ballotBoxId = "64ea41b3881e4bef81a2cddab7597ecb";
	private static final int N = 2;
	private static final SecureRandom RANDOM = new SecureRandom();
	private final int l = RANDOM.nextInt(5) + 1;

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	private final BallotBoxService ballotBoxService = mock(BallotBoxService.class);
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient = mock(MessageBrokerOrchestratorClient.class);
	private final SignatureKeystoreService<Alias> signatureKeystoreService = mock(SignatureKeystoreService.class);
	private final ControlComponentBallotBoxPayloadFileRepository controlComponentBallotBoxPayloadFileRepository = mock(
			ControlComponentBallotBoxPayloadFileRepository.class);
	private final ControlComponentShufflePayloadFileRepository controlComponentShufflePayloadFileRepository = mock(
			ControlComponentShufflePayloadFileRepository.class);

	private final MixDecryptOnlineService sut = new MixDecryptOnlineService(ballotBoxService, messageBrokerOrchestratorClient,
			controlComponentBallotBoxPayloadFileRepository, controlComponentShufflePayloadFileRepository, signatureKeystoreService);

	@BeforeAll
	static void setUpAll() {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");
	}

	@Nested
	@DisplayName("Test startOnlineMixing calls")
	class StartOnlineMixing {

		@Test
		@DisplayName("startOnlineMixing raises UncheckedIOException")
		void startOnlineMixingTest_messageBrokerOrchestratorClient_createMixDecryptOnline_raises_IOException() {
			doAnswer((invocation) -> {
				throw new IOException("invalid");
			}).when(messageBrokerOrchestratorClient).createMixDecryptOnline(any(), any());

			final UncheckedIOException uncheckedIOException =
					assertThrows(UncheckedIOException.class, () -> sut.startOnlineMixing(electionEventId, ballotBoxId));

			assertEquals("Failed to communicate with orchestrator.", uncheckedIOException.getMessage());
		}

		@Test
		@DisplayName("startOnlineMixing response is unsuccessful")
		void startOnlineMixingTest_response_unsuccessful() throws IOException {

			final Call<Void> callMock = (Call<Void>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.error(500, ResponseBody.create("", MediaType.parse("application/json"))));
			when(messageBrokerOrchestratorClient.createMixDecryptOnline(any(), any())).thenReturn(callMock);

			sut.startOnlineMixing(electionEventId, ballotBoxId);

			verify(messageBrokerOrchestratorClient, times(1)).createMixDecryptOnline(electionEventId, ballotBoxId);
			verify(ballotBoxService, times(0)).updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.MIXING);

		}

		@Test
		@DisplayName("happyPath")
		void startOnlineMixingTest_happyPath() throws IOException {

			final Call<Void> callMock = (Call<Void>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(null));
			when(messageBrokerOrchestratorClient.createMixDecryptOnline(any(), any())).thenReturn(callMock);
			when(ballotBoxService.updateBallotBoxStatus(any(), any())).thenReturn(BallotBoxStatus.MIXING);

			sut.startOnlineMixing(electionEventId, ballotBoxId);

			verify(messageBrokerOrchestratorClient, times(1)).createMixDecryptOnline(electionEventId, ballotBoxId);
			verify(ballotBoxService, times(1)).updateBallotBoxStatus(ballotBoxId, BallotBoxStatus.MIXING);

		}
	}

	@Nested
	@DisplayName("Test startOnlineMixing calls")
	class GetOnlineStatus {

		@Test
		@DisplayName("getOnlineStatus raises UncheckedIOException")
		void getOnlineStatus_messageBrokerOrchestratorClient_checkMixDecryptOnlineStatus_raises_IOException() {
			doAnswer((invocation) -> {
				throw new IOException("invalid");
			}).when(messageBrokerOrchestratorClient).checkMixDecryptOnlineStatus(any(), any());

			final UncheckedIOException uncheckedIOException =
					assertThrows(UncheckedIOException.class, () -> sut.getOnlineStatus(electionEventId, ballotBoxId));

			assertEquals("Failed to communicate with orchestrator.", uncheckedIOException.getMessage());
		}

		@Test
		@DisplayName("happy path")
		void getOnlineStatus_happyPath() throws IOException {

			final Call<BallotBoxStatus> callMock = (Call<BallotBoxStatus>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(BallotBoxStatus.MIXING));
			when(messageBrokerOrchestratorClient.checkMixDecryptOnlineStatus(any(), any())).thenReturn(callMock);

			sut.getOnlineStatus(electionEventId, ballotBoxId);

			verify(messageBrokerOrchestratorClient, times(1)).checkMixDecryptOnlineStatus(electionEventId, ballotBoxId);
		}
	}

	@Nested
	@DisplayName("Test downloadOnlineMixnetPayloads calls")
	class DownloadOnlineMixnetPayloads {

		private final int N_NODE_IDS = 4;

		private ControlComponentBallotBoxPayload controlComponentBallotBoxPayload;
		private List<ControlComponentShufflePayload> controlComponentShufflePayloads;
		private MixDecryptOnlinePayload mixDecryptOnlinePayload;

		@BeforeEach
		void createData() {
			final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
			final List<ElGamalMultiRecipientCiphertext> encryptedVotes = new ArrayList<>(elGamalGenerator.genRandomCiphertextVector(N, l));
			final ElGamalMultiRecipientPublicKey electionPublicKey = elGamalGenerator.genRandomPublicKey(1);
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
			final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
					zqGroupGenerator.genRandomZqElementVector(l));
			final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts,
					GroupVector.of(decryptionProof, decryptionProof));
			final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
			final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));
			final ElGamalMultiRecipientPublicKey remainingElectionPublicKey = elGamalGenerator.genRandomPublicKey(1);
			final ElGamalMultiRecipientPublicKey previousRemainingElectionPublicKey = elGamalGenerator.genRandomPublicKey(1);
			final ElGamalMultiRecipientPublicKey nodeElectionPublicKey = elGamalGenerator.genRandomPublicKey(1);

			controlComponentBallotBoxPayload = new ControlComponentBallotBoxPayload(electionEventId, ballotBoxId, gqGroup, encryptedVotes,
					electionPublicKey);
			controlComponentBallotBoxPayload.setSignature(new CryptoPrimitivesPayloadSignature("controlComponentBallotBoxPayload".getBytes(StandardCharsets.UTF_8), null));

			controlComponentShufflePayloads = new ArrayList<>();
			for (int nodeId = 1; nodeId <= N_NODE_IDS; nodeId++) {
				final ControlComponentShufflePayload mixnetShufflePayload = new ControlComponentShufflePayload(electionEventId, ballotBoxId, gqGroup,
						verifiableDecryptions,
						verifiableShuffle, remainingElectionPublicKey, previousRemainingElectionPublicKey, nodeElectionPublicKey, nodeId);
				mixnetShufflePayload.setSignature(
						new CryptoPrimitivesPayloadSignature("controlComponentShufflePayload".getBytes(StandardCharsets.UTF_8), null));
				controlComponentShufflePayloads.add(mixnetShufflePayload);
			}

			mixDecryptOnlinePayload = new MixDecryptOnlinePayload(electionEventId, ballotBoxId, controlComponentBallotBoxPayload,
					controlComponentShufflePayloads);
		}

		@Test
		@DisplayName("ballotBoxService.hasStatus(ballotBoxId, BallotBoxStatus.MIXED) return false")
		void ballotBoxService_hasStatus_return_false() {
			when(ballotBoxService.hasStatus(any(), any())).thenReturn(false);

			final IllegalArgumentException uncheckedIOException =
					assertThrows(IllegalArgumentException.class, () -> sut.downloadOnlineMixnetPayloads(electionEventId, ballotBoxId));

			assertEquals("Ballot box is not mixed [ballotBoxId : 64ea41b3881e4bef81a2cddab7597ecb]", uncheckedIOException.getMessage());
		}

		@Test
		@DisplayName("messageBrokerOrchestratorClient.downloadMixDecryptOnline raises IOException")
		void messageBrokerOrchestratorClient_downloadMixDecryptOnline_raises_IOException() {
			doAnswer((invocation) -> {
				throw new IOException("invalid");
			}).when(messageBrokerOrchestratorClient).downloadMixDecryptOnline(any(), any());

			final IllegalArgumentException uncheckedIOException =
					assertThrows(IllegalArgumentException.class, () -> sut.downloadOnlineMixnetPayloads(electionEventId, ballotBoxId));

			assertEquals("Ballot box is not mixed [ballotBoxId : 64ea41b3881e4bef81a2cddab7597ecb]", uncheckedIOException.getMessage());
		}

		@Test
		@DisplayName("signatureKeystoreService.verifySignature raises SignatureException")
		void verifySignature_raises_SignatureException() throws IOException, SignatureException {

			when(ballotBoxService.hasStatus(any(), any())).thenReturn(true);

			final Call<MixDecryptOnlinePayload> callMock = (Call<MixDecryptOnlinePayload>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(mixDecryptOnlinePayload));
			when(messageBrokerOrchestratorClient.downloadMixDecryptOnline(any(), any())).thenReturn(callMock);

			when(ballotBoxService.getBallotId(any())).thenReturn(ballotId);

			when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenThrow(SignatureException.class);

			final IllegalStateException exception =
					assertThrows(IllegalStateException.class, () -> sut.downloadOnlineMixnetPayloads(electionEventId, ballotBoxId));

			assertEquals(String.format("Could not verify the signature of ControlComponentBallotBoxPayload. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
							electionEventId, ballotId, ballotBoxId),
					exception.getMessage());
		}

		@Test
		@DisplayName("signatureKeystoreService.verifySignature MixnetInitialPayload return false")
		void verifySignature_MixnetInitialPayload_raises_InvalidPayloadSignatureException() throws IOException, SignatureException {

			when(ballotBoxService.hasStatus(any(), any())).thenReturn(true);

			final Call<MixDecryptOnlinePayload> callMock = (Call<MixDecryptOnlinePayload>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(mixDecryptOnlinePayload));
			when(messageBrokerOrchestratorClient.downloadMixDecryptOnline(any(), any())).thenReturn(callMock);

			when(ballotBoxService.getBallotId(any())).thenReturn(ballotId);

			when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(false);

			final InvalidPayloadSignatureException exception =
					assertThrows(InvalidPayloadSignatureException.class, () -> sut.downloadOnlineMixnetPayloads(electionEventId, ballotBoxId));

			assertEquals(String.format("Signature of payload ControlComponentBallotBoxPayload is invalid. [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
							electionEventId, ballotId, ballotBoxId),
					exception.getMessage());
			verify(ballotBoxService, times(1)).hasStatus(any(), any());
			verify(messageBrokerOrchestratorClient, times(1)).downloadMixDecryptOnline(any(), any());
			verify(ballotBoxService, times(1)).getBallotId(any());
			verify(signatureKeystoreService, times(1)).verifySignature(eq(Alias.CONTROL_COMPONENT_1), eq(controlComponentBallotBoxPayload), any(),
					eq(controlComponentBallotBoxPayload.getSignature().signatureContents()));
		}

		@Test
		@DisplayName("signatureKeystoreService.verifySignature ControlComponentShufflePayload 1 return false")
		void verifySignature_ControlComponentShufflePayload1_raises_InvalidPayloadSignatureException() throws IOException, SignatureException {

			when(ballotBoxService.hasStatus(any(), any())).thenReturn(true);

			final Call<MixDecryptOnlinePayload> callMock = (Call<MixDecryptOnlinePayload>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(mixDecryptOnlinePayload));
			when(messageBrokerOrchestratorClient.downloadMixDecryptOnline(any(), any())).thenReturn(callMock);

			when(ballotBoxService.getBallotId(any())).thenReturn(ballotId);

			when(signatureKeystoreService.verifySignature(any(), eq(controlComponentBallotBoxPayload), any(), any())).thenReturn(true);

			for (final ControlComponentShufflePayload payload : controlComponentShufflePayloads) {
				when(signatureKeystoreService.verifySignature(any(), eq(payload), any(), any()))
						.thenReturn(!(payload.getNodeId() == 1));
			}

			final InvalidPayloadSignatureException exception =
					assertThrows(InvalidPayloadSignatureException.class, () -> sut.downloadOnlineMixnetPayloads(electionEventId, ballotBoxId));

			assertEquals(String.format(
							"Signature of payload ControlComponentShufflePayload is invalid. [nodeId: %s, electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
							controlComponentShufflePayloads.get(0).getNodeId(), electionEventId, ballotId, ballotBoxId),
					exception.getMessage());
			verify(ballotBoxService, times(1)).hasStatus(any(), any());
			verify(messageBrokerOrchestratorClient, times(1)).downloadMixDecryptOnline(any(), any());
			verify(ballotBoxService, times(1)).getBallotId(any());
			verify(signatureKeystoreService, times(1)).verifySignature(eq(Alias.CONTROL_COMPONENT_1), eq(controlComponentBallotBoxPayload), any(),
					eq(controlComponentBallotBoxPayload.getSignature().signatureContents()));
		}

		@Test
		@DisplayName("signatureKeystoreService.verifySignature ControlComponentShufflePayload 3 return false")
		void verifySignature_ControlComponentShufflePayload_3_raises_InvalidPayloadSignatureException() throws IOException, SignatureException {

			when(ballotBoxService.hasStatus(any(), any())).thenReturn(true);

			final Call<MixDecryptOnlinePayload> callMock = (Call<MixDecryptOnlinePayload>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(mixDecryptOnlinePayload));
			when(messageBrokerOrchestratorClient.downloadMixDecryptOnline(any(), any())).thenReturn(callMock);

			when(ballotBoxService.getBallotId(any())).thenReturn(ballotId);

			when(signatureKeystoreService.verifySignature(any(), eq(controlComponentBallotBoxPayload), any(), any())).thenReturn(true);

			for (final ControlComponentShufflePayload payload : controlComponentShufflePayloads) {
				when(signatureKeystoreService.verifySignature(any(), eq(payload), any(), any()))
						.thenReturn(!(payload.getNodeId() == 3));
			}

			final InvalidPayloadSignatureException exception =
					assertThrows(InvalidPayloadSignatureException.class, () -> sut.downloadOnlineMixnetPayloads(electionEventId, ballotBoxId));

			assertEquals(String.format(
							"Signature of payload ControlComponentShufflePayload is invalid. [nodeId: %s, electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
							controlComponentShufflePayloads.get(2).getNodeId(), electionEventId, ballotId, ballotBoxId),
					exception.getMessage());
			verify(ballotBoxService, times(1)).hasStatus(any(), any());
			verify(messageBrokerOrchestratorClient, times(1)).downloadMixDecryptOnline(any(), any());
			verify(ballotBoxService, times(1)).getBallotId(any());
			verify(signatureKeystoreService, times(1)).verifySignature(eq(Alias.CONTROL_COMPONENT_1), eq(controlComponentBallotBoxPayload), any(),
					eq(controlComponentBallotBoxPayload.getSignature().signatureContents()));
		}

		@Test
		@DisplayName("happy path")
		void downloadOnlineMixnetPayloadsTest() throws IOException, SignatureException {

			when(ballotBoxService.hasStatus(any(), any())).thenReturn(true);

			final Call<MixDecryptOnlinePayload> callMock = (Call<MixDecryptOnlinePayload>) Mockito.mock(Call.class);
			when(callMock.execute()).thenReturn(Response.success(mixDecryptOnlinePayload));
			when(messageBrokerOrchestratorClient.downloadMixDecryptOnline(any(), any())).thenReturn(callMock);

			when(ballotBoxService.getBallotId(any())).thenReturn(ballotId);

			when(signatureKeystoreService.verifySignature(any(), eq(controlComponentBallotBoxPayload), any(), any())).thenReturn(true);
			when(controlComponentBallotBoxPayloadFileRepository.savePayload(any(), any(), any(), any())).thenReturn(Path.of("/controlComponentBallotBoxPayloadFile"));

			for (ControlComponentShufflePayload payload : controlComponentShufflePayloads) {
				when(signatureKeystoreService.verifySignature(any(), eq(payload), any(), any()))
						.thenReturn(true);
			}
			when(controlComponentShufflePayloadFileRepository.savePayload(any(), any(), any(), any())).thenReturn(Path.of("/controlComponentShufflePayloadFile"));

			when(ballotBoxService.updateBallotBoxStatus(any(), any())).thenReturn(BallotBoxStatus.DOWNLOADED);

			assertNotNull(sut);

			sut.downloadOnlineMixnetPayloads(electionEventId, ballotId);

			verify(ballotBoxService, times(1)).hasStatus(any(), any());
			verify(messageBrokerOrchestratorClient, times(1)).downloadMixDecryptOnline(any(), any());
			verify(ballotBoxService, times(1)).getBallotId(any());
			verify(signatureKeystoreService, times(1)).verifySignature(eq(Alias.CONTROL_COMPONENT_1), eq(controlComponentBallotBoxPayload), any(),
					eq(controlComponentBallotBoxPayload.getSignature().signatureContents()));
			verify(controlComponentBallotBoxPayloadFileRepository, times(1)).savePayload(any(), any(), any(), any());
			verify(controlComponentShufflePayloadFileRepository, times(N_NODE_IDS)).savePayload(any(), any(), any(), any());
			verify(ballotBoxService, times(1)).updateBallotBoxStatus(any(), any());
		}

	}

}
