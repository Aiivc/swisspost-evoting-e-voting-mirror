/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.confirmvote;

import static ch.post.it.evoting.domain.SharedQueue.CONTROL_COMPONENT;
import static ch.post.it.evoting.domain.SharedQueue.VOTING_SERVER;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.test.annotation.DirtiesContext;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.votingserver.ArtemisSupport;
import ch.post.it.evoting.votingserver.BroadcastIntegrationTestService;
import ch.post.it.evoting.votingserver.common.ConfirmationKeyInvalidException;
import ch.post.it.evoting.votingserver.orchestrator.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.orchestrator.messaging.ResponseCompletionService;
import ch.post.it.evoting.votingserver.orchestrator.messaging.Serializer;
import ch.post.it.evoting.votingserver.orchestrator.shelf.WorkflowShelfService;
import ch.post.it.evoting.votingserver.orchestrator.voting.CommandFacade;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTableSupplier;

class VoteCastReturnCodeServiceIT extends ArtemisSupport {

	private static final Random RANDOM = RandomFactory.createRandom();

	private static GqGroup encryptionGroup;
	private static ConfirmationKey confirmationKey;
	private static String electionEventId;
	private static String verificationCardSetId;
	private static String verificationCardId;
	private static ContextIds contextIds;

	@SpyBean
	SignatureKeystore<Alias> signatureKeystore;
	@SpyBean
	ExtractVCCAlgorithm extractVCCAlgorithm;
	@SpyBean
	VerificationCardService verificationCardService;
	private VoteCastReturnCodeService voteCastReturnCodeService;
	@Autowired
	private BroadcastIntegrationTestService broadcastIntegrationTestService;
	@Autowired
	private MessageHandler messageHandler;
	@Autowired
	private CommandFacade commandFacade;
	@Autowired
	private Serializer serializer;
	@Autowired
	private WorkflowShelfService workflowShelfService;
	@Autowired
	private ResponseCompletionService responseCompletionService;
	@Autowired
	private ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier;
	@Autowired
	private Hash hash;

	@BeforeAll
	static void setUpAll() {
		encryptionGroup = GroupTestData.getGqGroup();
		final GqElement randomGqElement = new GqGroupGenerator(encryptionGroup).genMember();
		electionEventId = RANDOM.genRandomString(ID_LENGTH, Base16Alphabet.getInstance());
		verificationCardSetId = RANDOM.genRandomString(ID_LENGTH, Base16Alphabet.getInstance());
		verificationCardId = RANDOM.genRandomString(ID_LENGTH, Base16Alphabet.getInstance());
		contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		confirmationKey = new ConfirmationKey(contextIds, randomGqElement);
	}

	@BeforeEach
	void setup() throws SignatureException {
		final ElectionEventService electionEventService = mock(ElectionEventService.class);

		when(electionEventService.getEncryptionGroup(electionEventId)).thenReturn(encryptionGroup);

		doReturn(true).when(signatureKeystore).verifySignature(any(), any(), any(), any());
		doReturn(new byte[] { 1, 2, 3 }).when(signatureKeystore).generateSignature(any(), any());
		doReturn(new ExtractVCCOutput("12345678")).when(extractVCCAlgorithm).extractVCC(any(), any());
		doNothing().when(verificationCardService).saveConfirmingState(any());
		doNothing().when(verificationCardService).saveConfirmedState(any(), any());
		doReturn(5).when(verificationCardService).incrementConfirmationAttempts(any());

		voteCastReturnCodeService = new VoteCastReturnCodeService(extractVCCAlgorithm, electionEventService, verificationCardService,
				signatureKeystore, returnCodesMappingTableSupplier, messageHandler, commandFacade, serializer, workflowShelfService,
				responseCompletionService);
	}

	@Test
	@DisplayName("Process create LVCC Share Contributions")
	@DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
	void happyPath() throws InterruptedException {

		final Context firstContext = Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH;
		final Context secondContext = Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH;

		final CountDownLatch serviceCountDownLatch = new CountDownLatch(1);

		final VotingServerConfirmPayload votingServerConfirmPayload = genRequestPayload();

		final BigInteger confirmationKeyValue = votingServerConfirmPayload.getConfirmationKey().element().getValue();
		final String confirmationKeyAsString = Base64.getEncoder().encodeToString(hash.recursiveHash(HashableBigInteger.from(confirmationKeyValue)));

		final String contextId = String.join("-",
				Arrays.asList(electionEventId, verificationCardSetId, verificationCardId, confirmationKeyAsString));

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("service-pool-"));

		// Call the service in a separate thread and wait for the results.
		executorService.execute(() -> {
			final String correlationId = voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds,
					votingServerConfirmPayload.getConfirmationKey().element());
			voteCastReturnCodeService.waitForResponse(correlationId);
			serviceCountDownLatch.countDown();
		});

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(firstContext, contextId, 30, SECONDS);

		broadcastIntegrationTestService.respondWith(CONTROL_COMPONENT, VOTING_SERVER,
				this::getLongVoteCastReturnCodesShareHashResponsePayload);

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(secondContext, contextId, 30, SECONDS);

		broadcastIntegrationTestService.respondWith(CONTROL_COMPONENT, VOTING_SERVER,
				this::generateControlComponentlVCCSharePayload);

		assertTrue(serviceCountDownLatch.await(30, SECONDS));
	}

	@Test
	@DisplayName("Process create LVCC Share Contributions with wrong verification")
	@DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
	void verifylVCCShareWithControlComponentlVCCSharePayloadNotVerifiedReturnsBadRequest() throws InterruptedException {

		final Context firstContext = Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH;
		final Context secondContext = Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH;

		final CountDownLatch serviceCountDownLatch = new CountDownLatch(1);

		final VotingServerConfirmPayload votingServerConfirmPayload = genRequestPayload();

		final BigInteger confirmationKeyValue = votingServerConfirmPayload.getConfirmationKey().element().getValue();
		final String confirmationKeyAsString = Base64.getEncoder().encodeToString(hash.recursiveHash(HashableBigInteger.from(confirmationKeyValue)));

		final String contextId = String.join("-",
				Arrays.asList(electionEventId, verificationCardSetId, verificationCardId, confirmationKeyAsString));

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		//Send the HTTP request in a separate thread and wait for the results.
		executorService.execute(() -> {

			final String correlationId = voteCastReturnCodeService.retrieveShortVoteCastCode(contextIds,
					votingServerConfirmPayload.getConfirmationKey().element());
			assertThrows(ConfirmationKeyInvalidException.class, () -> voteCastReturnCodeService.waitForResponse(correlationId));
			serviceCountDownLatch.countDown();
		});

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(firstContext, contextId, 30, SECONDS);

		broadcastIntegrationTestService.respondWith(CONTROL_COMPONENT, VOTING_SERVER,
				this::getLongVoteCastReturnCodesShareHashResponsePayload);

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(secondContext, contextId, 30, SECONDS);

		broadcastIntegrationTestService.respondWith(CONTROL_COMPONENT, VOTING_SERVER,
				this::generateControlComponentlVCCSharePayloadNotVerified);

		assertTrue(serviceCountDownLatch.await(30, SECONDS));
	}

	private ControlComponenthlVCCPayload getLongVoteCastReturnCodesShareHashResponsePayload(final Integer nodeId) {
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature("randomSignatureContents".getBytes(StandardCharsets.UTF_8));
		return new ControlComponenthlVCCPayload(encryptionGroup, nodeId, "E1A6F972679C8BD8A7C25C400A842EE7", confirmationKey, signature);
	}

	private VotingServerConfirmPayload genRequestPayload() {
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature("".getBytes(StandardCharsets.UTF_8));
		return new VotingServerConfirmPayload(encryptionGroup, confirmationKey, signature);
	}

	private ControlComponentlVCCSharePayload generateControlComponentlVCCSharePayload(final Integer nodeId) {
		final GqElement randomGqElement = new GqGroupGenerator(encryptionGroup).genMember();
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = new LongVoteCastReturnCodesShare(electionEventId,
				verificationCardSetId, verificationCardId, nodeId, randomGqElement);
		final ControlComponentlVCCSharePayload longReturnCodesSharePayload = new ControlComponentlVCCSharePayload(electionEventId,
				verificationCardSetId, verificationCardId, nodeId, encryptionGroup, longVoteCastReturnCodesShare, true, confirmationKey);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(new byte[] {});
		longReturnCodesSharePayload.setSignature(signature);
		return longReturnCodesSharePayload;
	}

	private ControlComponentlVCCSharePayload generateControlComponentlVCCSharePayloadNotVerified(final Integer nodeId) {
		final ControlComponentlVCCSharePayload longReturnCodesSharePayload = new ControlComponentlVCCSharePayload(encryptionGroup, electionEventId,
				verificationCardSetId, verificationCardId, nodeId, confirmationKey, false);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(new byte[] {});
		longReturnCodesSharePayload.setSignature(signature);
		return longReturnCodesSharePayload;
	}
}
