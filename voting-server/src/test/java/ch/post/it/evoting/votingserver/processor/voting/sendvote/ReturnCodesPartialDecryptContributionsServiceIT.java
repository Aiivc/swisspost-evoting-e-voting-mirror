/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.sendvote;

import static ch.post.it.evoting.domain.SharedQueue.CONTROL_COMPONENT;
import static ch.post.it.evoting.domain.SharedQueue.VOTING_SERVER;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.CommandService;
import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.votingserver.ArtemisSupport;
import ch.post.it.evoting.votingserver.BroadcastIntegrationTestService;
import ch.post.it.evoting.votingserver.orchestrator.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.orchestrator.messaging.ResponseCompletionService;
import ch.post.it.evoting.votingserver.orchestrator.messaging.Serializer;
import ch.post.it.evoting.votingserver.orchestrator.shelf.WorkflowShelfService;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.voting.ReturnCodesMappingTableSupplier;

@DisplayName("ReturnCodesPartialDecryptContributionsControllerIT end to end integration test")
class ReturnCodesPartialDecryptContributionsServiceIT extends ArtemisSupport {

	@Autowired
	private ExtractCRCAlgorithm extractCRCAlgorithm;
	private ElectionEventService electionEventServiceMock;
	@Autowired
	private VerificationCardService verificationCardService;
	@Autowired
	private SignatureKeystore<Alias> signatureKeystoreService;
	@Autowired
	private ReturnCodesMappingTableSupplier returnCodesMappingTableSupplier;
	@Autowired
	private PrimesMappingTableAlgorithms primesMappingTableAlgorithms;
	@Autowired
	private ResponseCompletionService responseCompletionService;
	@Autowired
	private MessageHandler messageHandler;
	@Autowired
	private CommandService commandService;
	@Autowired
	private Serializer serializer;
	@Autowired
	private WorkflowShelfService workflowShelfService;
	private ChoiceReturnCodesService choiceReturnCodesService;
	@Autowired
	private BroadcastIntegrationTestService broadcastIntegrationTestService;
	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void beforeEach() {
		electionEventServiceMock = mock(ElectionEventService.class);
		choiceReturnCodesService = new ChoiceReturnCodesService(extractCRCAlgorithm, electionEventServiceMock,
				verificationCardService, signatureKeystoreService, returnCodesMappingTableSupplier, primesMappingTableAlgorithms,
				responseCompletionService, messageHandler, commandService, serializer, workflowShelfService);
	}

	@Test
	@DisplayName("Process VotingServerEncryptedVotePayload, happy path")
	void firstTimeCommand() throws IOException, InterruptedException {
		final String electionEventId = "E3E3C2FD8A16489291C5C24E7B74B26E";
		final String verificationCardSetId = "E77DBE3C70874EA584C490A0C6AC0CA4";
		final String verificationCardId = "DD4063884C144446A6DFB63C42EB9E86";
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		final Context context = Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC;
		final String credentialId = "D82843687647805B09E514C46C776FAD";

		final CountDownLatch webClientCountDownLatch = new CountDownLatch(1);

		final Resource payloadsResource = new ClassPathResource("/orchestrator/voting/sendvote/voting-server-encrypted-vote-payload.json");

		final VotingServerEncryptedVotePayload requestPayload = objectMapper.readValue(payloadsResource.getFile(),
				VotingServerEncryptedVotePayload.class);

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		when(electionEventServiceMock.getEncryptionGroup(any())).thenReturn(requestPayload.getEncryptionGroup());

		//Send the HTTP request in a separate thread and wait for the results.
		executorService.execute(() -> {
			choiceReturnCodesService.retrieveShortChoiceReturnCodes(contextIds, credentialId,
					requestPayload.getEncryptedVerifiableVote());
			webClientCountDownLatch.countDown();
		});

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(context, contextId, 30, SECONDS);

		final Resource ccPayloadsResource = new ClassPathResource("/orchestrator/voting/sendvote/control-component-partial-decrypt-payloads.json");
		final List<ControlComponentPartialDecryptPayload> responsePayloads = objectMapper
				.readValue(ccPayloadsResource.getFile(), new TypeReference<>() {
				});

		broadcastIntegrationTestService.respondWith(CONTROL_COMPONENT, VOTING_SERVER, nodeId -> responsePayloads.get(nodeId - 1));

		broadcastIntegrationTestService.awaitBroadcastResponseSaved(context, contextId, 30, SECONDS);

		final List<ControlComponentPartialDecryptPayload> resPayloads = broadcastIntegrationTestService.getResponsePayloads(context, contextId,
				ControlComponentPartialDecryptPayload.class);

		broadcastIntegrationTestService.respondWith(CONTROL_COMPONENT, VOTING_SERVER, nodeId -> resPayloads.get(nodeId - 1));

		assertEquals(4, resPayloads.size());

		assertTrue(webClientCountDownLatch.await(30, SECONDS));
	}

}
