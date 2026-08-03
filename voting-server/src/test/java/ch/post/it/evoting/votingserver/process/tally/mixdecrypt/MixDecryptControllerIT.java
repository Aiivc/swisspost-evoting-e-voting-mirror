/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.tally.mixdecrypt;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import static ch.post.it.evoting.domain.SharedQueue.CONTROL_COMPONENT_QUEUE;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_MESSAGE_TYPE;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_TENANT_ID;
import static ch.post.it.evoting.domain.SharedQueue.VOTING_SERVER_ADDRESS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;
import static ch.post.it.evoting.votingserver.TestKeyStoreInitializer.KEYSTORE_FILENAME_PATH;
import static ch.post.it.evoting.votingserver.TestKeyStoreInitializer.KEYSTORE_PASSWORD_FILENAME_PATH;

import java.io.IOException;
import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.test.web.reactive.server.WebTestClient;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.generators.ControlComponentBallotBoxPayloadGenerator;
import ch.post.it.evoting.domain.generators.ControlComponentShufflePayloadGenerator;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRawPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineResponsePayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.tally.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.votingserver.ArtemisSupport;
import ch.post.it.evoting.votingserver.BroadcastIntegrationTestService;
import ch.post.it.evoting.votingserver.TestDatabaseCleanUpService;
import ch.post.it.evoting.votingserver.TestSigner;
import ch.post.it.evoting.votingserver.process.BallotBoxEntity;
import ch.post.it.evoting.votingserver.process.BallotBoxRepository;
import ch.post.it.evoting.votingserver.process.BallotBoxStateEntity;
import ch.post.it.evoting.votingserver.process.BallotBoxStateRepository;
import ch.post.it.evoting.votingserver.process.BallotBoxStateService;
import ch.post.it.evoting.votingserver.process.ElectionEventEntity;
import ch.post.it.evoting.votingserver.process.ElectionEventService;
import ch.post.it.evoting.votingserver.process.VerificationCardSetEntity;
import ch.post.it.evoting.votingserver.process.VerificationCardSetRepository;

@DisplayName("MixDecryptOnlineController end to end integration test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@AutoConfigureWebTestClient
class MixDecryptControllerIT extends ArtemisSupport {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptControllerIT.class);
	private static final Random random = RandomFactory.createRandom();
	private static final String MIX_DEC_ONLINE_PATH = "tally/mixonline";
	private static final String BASE_URL = "/api/v1/" + MIX_DEC_ONLINE_PATH + "/electionevent/{electionevent}/ballotbox/{ballotboxid}";
	private static final String MIX_URL = BASE_URL + "/mix";
	private static final String STATUS_URL = BASE_URL + "/status";
	private static final String DOWNLOAD_URL = BASE_URL + "/download";

	private static final String VERIFICATION_CARD_SET_ID = UUIDGenerator.getInstance().generate();

	private static String ballotBoxId;
	private static String electionEventId;
	private static JsonMapper domainMapper;
	private static ImmutableList<ControlComponentBallotBoxPayload> controlComponentBallotBoxPayloads;
	private static ImmutableList<ControlComponentShufflePayload> responseControlComponentShufflePayloads;

	@Autowired
	private WebTestClient webTestClient;

	@Autowired
	private MixDecryptOnlinePayloadService mixDecryptOnlinePayloadService;

	@Autowired
	private ControlComponentBallotBoxPayloadRepository controlComponentBallotBoxPayloadRepository;

	@Autowired
	private ControlComponentShufflePayloadRepository controlComponentShufflePayloadRepository;

	@Autowired
	private BroadcastIntegrationTestService broadcastIntegrationTestService;

	@Autowired
	private JmsTemplate jmsTemplate;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private BallotBoxStateService ballotBoxStateService;

	@Autowired
	private BallotBoxStateRepository ballotBoxStateRepository;

	@BeforeAll
	static void setup(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final VerificationCardSetRepository verificationCardSetRepository,
			@Autowired
			final BallotBoxRepository ballotBoxRepository,
			@Autowired
			final BallotBoxStateService ballotBoxStateService) {

		domainMapper = DomainJsonMapper.getNewInstance();

		// Responses for each node
		final ControlComponentBallotBoxPayloadGenerator controlComponentBallotBoxPayloadGenerator = new ControlComponentBallotBoxPayloadGenerator();
		controlComponentBallotBoxPayloads = controlComponentBallotBoxPayloadGenerator.generate();
		final ControlComponentBallotBoxPayload controlComponentBallotBoxPayload = controlComponentBallotBoxPayloads.get(0);
		electionEventId = controlComponentBallotBoxPayload.getElectionEventId();
		ballotBoxId = controlComponentBallotBoxPayload.getBallotBoxId();

		final ControlComponentShufflePayloadGenerator controlComponentShufflePayloadGenerator = new ControlComponentShufflePayloadGenerator();
		final int numberOfMixedVotes = controlComponentBallotBoxPayload.getConfirmedEncryptedVotes().size();
		final int numberOfWriteInsPlusOne = controlComponentBallotBoxPayload.getConfirmedEncryptedVotes().get(0).encryptedVote().size();
		responseControlComponentShufflePayloads = controlComponentShufflePayloadGenerator.generate(electionEventId, ballotBoxId,
				numberOfMixedVotes, numberOfWriteInsPlusOne);

		final ElectionEventEntity electionEventEntity = electionEventService.save(electionEventId,
				controlComponentBallotBoxPayload.getEncryptionGroup());

		// A ballot box (and its verification card set) must exist for the mixing state's foreign key.
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity.Builder()
				.setVerificationCardSetId(VERIFICATION_CARD_SET_ID)
				.setElectionEventEntity(electionEventEntity)
				.setVerificationCardSetDescription("description")
				.setVerificationCardSetAlias("alias-123")
				.setElectoralModelContext(ElectionEventContextPayloadGenerator.generateElectoralModelContext())
				.build();
		verificationCardSetRepository.save(verificationCardSetEntity);

		final LocalDateTime ballotBoxTime = LocalDateTime.of(2020, 1, 1, 0, 0);
		final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity.Builder()
				.setBallotBoxId(ballotBoxId)
				.setVerificationCardSetEntity(verificationCardSetEntity)
				.setBallotBoxStartTime(ballotBoxTime)
				.setBallotBoxFinishTime(ballotBoxTime)
				.setTestBallotBox(false)
				.setGracePeriod(0)
				.setPrimesMappingTable(new ImmutableByteArray(new byte[] { 0 }))
				.build();
		ballotBoxRepository.save(ballotBoxEntity);

		ballotBoxStateService.saveBallotBoxStates(ImmutableList.of(new BallotBoxStateEntity(ballotBoxId)));
	}

	@AfterEach
	void cleanUpDatabase() {
		controlComponentShufflePayloadRepository.deleteAll();
		controlComponentBallotBoxPayloadRepository.deleteAll();
		// Reset the ballot box state so that the ordered tests are independent.
		ballotBoxStateRepository.deleteAll();
		ballotBoxStateService.saveBallotBoxStates(ImmutableList.of(new BallotBoxStateEntity(ballotBoxId)));
		// Discard any broadcast correlation id left over by a test that did not await all its broadcasts.
		broadcastIntegrationTestService.clearCorrelationQueue();
	}

	@AfterAll
	static void cleanUpElectionEvent(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService,
			@Autowired
			final BallotBoxStateRepository ballotBoxStateRepository,
			@Autowired
			final BallotBoxRepository ballotBoxRepository,
			@Autowired
			final VerificationCardSetRepository verificationCardSetRepository) {
		// Delete in foreign-key-safe order before removing the election event.
		ballotBoxStateRepository.deleteAll();
		ballotBoxRepository.deleteAll();
		verificationCardSetRepository.deleteAll();
		testDatabaseCleanUpService.cleanUp();
	}

	@Test
	@Order(1)
	@DisplayName("mix happy path")
	void happyPath() throws Exception {
		final CompletableFuture<WebTestClient.ResponseSpec> resultFuture = new CompletableFuture<>();

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		//Send the HTTP request in a separate thread and wait for the results.
		executorService.execute(() -> {
			try {
				final WebTestClient.ResponseSpec response = webTestClient.put()
						.uri(uriBuilder -> uriBuilder
								.path(MIX_URL)
								.build(electionEventId, ballotBoxId))
						.accept(MediaType.APPLICATION_JSON)
						.exchange();

				resultFuture.complete(response);

			} catch (final Exception ex) {
				resultFuture.completeExceptionally(ex);
			}
		});

		// Waits for requests to be sent to each Control Component and provides the 4 answers.
		getMixnetInitialCiphertextsProcessor();

		IntStream.rangeClosed(1, 4).forEach(listenAndWriteToQueues(responseControlComponentShufflePayloads));

		final WebTestClient.ResponseSpec response = resultFuture.get();

		response.expectStatus().isAccepted();

		assertNull(response.expectBody(MixDecryptOnlineRequestPayload.class).returnResult().getResponseBody());

		// Wait till the status is MIXED
		final CompletableFuture<Boolean> future = new CompletableFuture<>();
		try (final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1)) {
			final ScheduledFuture<?> poller = scheduler.scheduleAtFixedRate(() -> {
				if (Objects.equals((webTestClient.get()
						.uri(uriBuilder -> uriBuilder
								.path(STATUS_URL)
								.build(electionEventId, ballotBoxId))
						.accept(MediaType.APPLICATION_JSON)
						.exchange()
						.expectBody(BallotBoxStatus.class)
						.returnResult()
						.getResponseBody()
				), BallotBoxStatus.MIXED)) {
					future.complete(true);
				}
			}, 0, 100, TimeUnit.MILLISECONDS);

			try {
				future.orTimeout(3, TimeUnit.SECONDS).join();
			} finally {
				poller.cancel(true);
				scheduler.shutdown();
			}
		}

		// Download the processed MixDecryptOnlineRequestPayload
		final WebTestClient.ResponseSpec responseSpec = webTestClient.get()
				.uri(uriBuilder -> uriBuilder
						.path(DOWNLOAD_URL)
						.build(electionEventId, ballotBoxId))
				.accept(MediaType.APPLICATION_JSON)
				.exchange();

		responseSpec.expectStatus().isOk();

		final MixDecryptOnlineRawPayload payload = responseSpec.expectBody(MixDecryptOnlineRawPayload.class).returnResult().getResponseBody();

		assertNotNull(payload);
		assertEquals(electionEventId, payload.electionEventId());
		assertEquals(ballotBoxId, payload.ballotBoxId());
		assertNotNull(payload.controlComponentShuffleRawPayloads());
		assertEquals(4, payload.controlComponentShuffleRawPayloads().size());
	}

	private void getMixnetInitialCiphertextsProcessor() throws InterruptedException {
		final String encryptedConfirmedVotesHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());

		// All control components agree on the same list of confirmed votes.
		respondWithControlComponentVotesHashPayloads(nodeId -> encryptedConfirmedVotesHash);
	}

	private void getMixnetInitialCiphertextsProcessorWithInconsistentView() throws InterruptedException {
		// The control components disagree on the list of confirmed votes: the first node returns a different hash than the others.
		final String consistentHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());
		final String divergentHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());

		respondWithControlComponentVotesHashPayloads(nodeId -> nodeId == 1 ? divergentHash : consistentHash);
	}

	private void respondWithControlComponentVotesHashPayloads(final IntFunction<String> encryptedConfirmedVotesHashByNodeId)
			throws InterruptedException {
		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(30, SECONDS);

		// Simulates Control Components answers, one for each node.
		broadcastIntegrationTestService.respondWith(
				nodeId -> signedControlComponentVotesHashPayload(nodeId, encryptedConfirmedVotesHashByNodeId.apply(nodeId)));
	}

	private ControlComponentVotesHashPayload signedControlComponentVotesHashPayload(final int nodeId, final String encryptedConfirmedVotesHash) {
		final ControlComponentVotesHashPayload controlComponentVotesHashPayload = new ControlComponentVotesHashPayload(electionEventId, ballotBoxId,
				nodeId, encryptedConfirmedVotesHash);
		try {
			final TestSigner controlComponentSigner = new TestSigner(KEYSTORE_FILENAME_PATH, KEYSTORE_PASSWORD_FILENAME_PATH,
					Alias.getControlComponentByNodeId(nodeId));
			controlComponentSigner.sign(controlComponentVotesHashPayload,
					ChannelSecurityContextData.controlComponentVotesHash(nodeId, electionEventId, ballotBoxId));
		} catch (final IOException | SignatureException e) {
			throw new IllegalStateException("Failed to test sign control component votes hash payload", e);
		}

		return controlComponentVotesHashPayload;
	}

	private IntConsumer listenAndWriteToQueues(final ImmutableList<ControlComponentShufflePayload> mixnetShufflePayloads) {

		return nodeId -> {

			// Wait for request
			final String queueName = CONTROL_COMPONENT_QUEUE + nodeId;
			final Message requestMessage = jmsTemplate.receive(queueName);

			LOGGER.debug("Message[nodeId: {}, queueName: {}]: {}", nodeId, queueName, requestMessage);

			// Check request
			assertNotNull(requestMessage);

			final String correlationId;
			try {
				correlationId = requestMessage.getJMSCorrelationID();
			} catch (final JMSException e) {
				throw new RuntimeException(e);
			}
			assertNotNull(correlationId);

			final byte[] body;
			try {
				body = requestMessage.getBody(byte[].class);
				assertNotNull(body);
			} catch (final JMSException e) {
				throw new RuntimeException(e);
			}
			LOGGER.debug("Message received. [correlationId: {}]", correlationId);

			// Create response
			final MixDecryptOnlineRequestPayload payload = domainMapper.readValue(body, MixDecryptOnlineRequestPayload.class);

			assert (payload.controlComponentShufflePayloads().size() == nodeId - 1);

			final ControlComponentBallotBoxPayload controlComponentBallotBoxPayload = controlComponentBallotBoxPayloads.get(nodeId - 1);
			final ControlComponentShufflePayload controlComponentShufflePayload = mixnetShufflePayloads.get(nodeId - 1);

			final byte[] responsePayload = domainMapper.writeValueAsBytes(
					new MixDecryptOnlineResponsePayload(controlComponentBallotBoxPayload, controlComponentShufflePayload));

			// Send response
			jmsTemplate.convertAndSend(VOTING_SERVER_ADDRESS, responsePayload, jmsMessage -> {
				jmsMessage.setJMSCorrelationID(correlationId);
				jmsMessage.setStringProperty(MESSAGE_HEADER_MESSAGE_TYPE, MixDecryptOnlineResponsePayload.class.getName());
				jmsMessage.setStringProperty(MESSAGE_HEADER_TENANT_ID, contextHolder.getValue(TENANT_ID));
				return jmsMessage;
			});
			LOGGER.debug("Response sent. [correlationId: {}]", correlationId);
		};
	}

	@Test
	@Order(2)
	@DisplayName("check status when not yet Started")
	void checkStatusWhenNotStarted() {

		//Send the HTTP request in a separate thread and wait for the results.
		final BallotBoxStatus result = webTestClient.get()
				.uri(uriBuilder -> uriBuilder
						.path(STATUS_URL)
						.build(electionEventId, ballotBoxId))
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectBody(BallotBoxStatus.class)
				.returnResult()
				.getResponseBody();

		assertEquals(BallotBoxStatus.MIXING_NOT_STARTED, result);
	}

	@Test
	@Order(3)
	@DisplayName("check status when uncompleted")
	void checkStatusWhenUncompleted() {

		// Move the ballot box to the MIXING state.
		ballotBoxStateService.updateStatus(ballotBoxId, BallotBoxStatus.MIXING);

		//Send the HTTP request in a separate thread and wait for the results.
		final BallotBoxStatus result = webTestClient.get()
				.uri(uriBuilder -> uriBuilder
						.path(STATUS_URL)
						.build(electionEventId, ballotBoxId))
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectBody(BallotBoxStatus.class)
				.returnResult()
				.getResponseBody();

		assertEquals(BallotBoxStatus.MIXING, result);
	}

	@Test
	@Order(4)
	@DisplayName("check status when done processing")
	void checkStatusWhenDoneProcessing() {

		// Move the ballot box to the MIXED state.
		ballotBoxStateService.updateStatus(ballotBoxId, BallotBoxStatus.MIXING);
		ballotBoxStateService.updateStatus(ballotBoxId, BallotBoxStatus.MIXED);

		//Send the HTTP request in a separate thread and wait for the results.
		final BallotBoxStatus result = webTestClient.get()
				.uri(uriBuilder -> uriBuilder
						.path(STATUS_URL)
						.build(electionEventId, ballotBoxId))
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectBody(BallotBoxStatus.class)
				.returnResult()
				.getResponseBody();

		assertEquals(BallotBoxStatus.MIXED, result);
	}

	@Test
	@Order(5)
	@DisplayName("download MixDecryptOnlineRequestPayload when status is uncompleted")
	void downloadPayloadWhenUncompleted() throws Exception {

		final CompletableFuture<WebTestClient.ResponseSpec> resultFuture = new CompletableFuture<>();

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		IntStream.rangeClosed(1, 2).forEach(node ->
				mixDecryptOnlinePayloadService.saveControlComponentShufflePayload(responseControlComponentShufflePayloads.get(node - 1))
		);

		//Send the HTTP request in a separate thread and wait for the results.
		executorService.execute(() -> {

			try {
				final WebTestClient.ResponseSpec response = webTestClient.get()
						.uri(uriBuilder -> uriBuilder
								.path(DOWNLOAD_URL)
								.build(electionEventId, ballotBoxId))
						.accept(MediaType.APPLICATION_JSON)
						.exchange();

				resultFuture.complete(response);

			} catch (final Exception ex) {
				resultFuture.completeExceptionally(ex);
			}
		});

		final WebTestClient.ResponseSpec response = resultFuture.get();

		response.expectStatus().isNotFound();

		final MixDecryptOnlineRequestPayload payload = response.expectBody(MixDecryptOnlineRequestPayload.class).returnResult().getResponseBody();

		assertNull(payload);
	}

	@Test
	@Order(6)
	@DisplayName("download MixDecryptOnlineRequestPayload when status completed")
	void downloadPayloadWhenCompleted() throws Exception {

		final CompletableFuture<WebTestClient.ResponseSpec> resultFuture = new CompletableFuture<>();

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		IntStream.rangeClosed(1, controlComponentBallotBoxPayloads.size()).forEach(node ->
				mixDecryptOnlinePayloadService.saveControlComponentBallotBoxPayload(controlComponentBallotBoxPayloads.get(node - 1))
		);

		IntStream.rangeClosed(1, responseControlComponentShufflePayloads.size()).forEach(node ->
				mixDecryptOnlinePayloadService.saveControlComponentShufflePayload(responseControlComponentShufflePayloads.get(node - 1))
		);

		//Send the HTTP request in a separate thread and wait for the results.
		executorService.execute(() -> {

			try {
				final WebTestClient.ResponseSpec response = webTestClient.get()
						.uri(uriBuilder -> uriBuilder
								.path(DOWNLOAD_URL)
								.build(electionEventId, ballotBoxId))
						.accept(MediaType.APPLICATION_JSON)
						.exchange();

				resultFuture.complete(response);

			} catch (final Exception ex) {
				resultFuture.completeExceptionally(ex);
			}
		});

		final WebTestClient.ResponseSpec response = resultFuture.get();

		response.expectStatus().isOk();

		final MixDecryptOnlineRawPayload payload = response.expectBody(MixDecryptOnlineRawPayload.class).returnResult().getResponseBody();

		assertNotNull(payload);
		assertEquals(electionEventId, payload.electionEventId());
		assertEquals(ballotBoxId, payload.ballotBoxId());
		assertNotNull(payload.controlComponentBallotBoxRawPayloads());
		assertNotNull(payload.controlComponentShuffleRawPayloads());
		assertEquals(4, payload.controlComponentShuffleRawPayloads().size());
	}

	@Test
	@Order(7)
	@DisplayName("mix with an inconsistent view of confirmed votes moves the ballot box to MIXING_ERROR")
	void mixWithInconsistentViewMovesToMixingError() throws Exception {
		final CompletableFuture<WebTestClient.ResponseSpec> resultFuture = new CompletableFuture<>();

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		executorService.execute(() -> {
			try {
				final WebTestClient.ResponseSpec response = webTestClient.put()
						.uri(uriBuilder -> uriBuilder
								.path(MIX_URL)
								.build(electionEventId, ballotBoxId))
						.accept(MediaType.APPLICATION_JSON)
						.exchange();

				resultFuture.complete(response);

			} catch (final Exception ex) {
				resultFuture.completeExceptionally(ex);
			}
		});

		// Waits for requests to be sent to each Control Component and provides 4 answers with an inconsistent view of the confirmed votes.
		getMixnetInitialCiphertextsProcessorWithInconsistentView();

		final WebTestClient.ResponseSpec response = resultFuture.get();
		response.expectStatus().isAccepted();

		// Wait till the status is MIXING_ERROR.
		final CompletableFuture<Boolean> future = new CompletableFuture<>();
		try (final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1)) {
			final ScheduledFuture<?> poller = scheduler.scheduleAtFixedRate(() -> {
				if (Objects.equals((webTestClient.get()
						.uri(uriBuilder -> uriBuilder
								.path(STATUS_URL)
								.build(electionEventId, ballotBoxId))
						.accept(MediaType.APPLICATION_JSON)
						.exchange()
						.expectBody(BallotBoxStatus.class)
						.returnResult()
						.getResponseBody()
				), BallotBoxStatus.MIXING_ERROR)) {
					future.complete(true);
				}
			}, 0, 100, TimeUnit.MILLISECONDS);

			try {
				future.orTimeout(5, TimeUnit.SECONDS).join();
			} finally {
				poller.cancel(true);
				scheduler.shutdown();
			}
		}

		// The inconsistent view halts the mixing in the error status.
		final BallotBoxStateEntity ballotBoxStateEntity = ballotBoxStateRepository.findById(ballotBoxId).orElseThrow();
		assertEquals(BallotBoxStatus.MIXING_ERROR, ballotBoxStateEntity.getStatus());
	}

}
