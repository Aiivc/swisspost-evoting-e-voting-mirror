/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SignatureException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.annotation.DirtiesContext;

import ch.post.it.evoting.commandmessaging.Command;
import ch.post.it.evoting.commandmessaging.CommandId;
import ch.post.it.evoting.commandmessaging.CommandService;
import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.controlcomponents.ElectionContextService;
import ch.post.it.evoting.controlcomponents.ElectionEventEntity;
import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponents.VerificationCard;
import ch.post.it.evoting.controlcomponents.VerificationCardService;
import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.controlcomponents.voting.VotingIntegrationTestBase;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

@DisplayName("ElectionContextProcessor consuming")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ElectionContextProcessorIT extends VotingIntegrationTestBase {

	private static final Random RANDOM = RandomFactory.createRandom();

	private static byte[] electionContextPayloadBytes;
	private static byte[] invalidElectionContextPayloadBytes;
	private static String electionEventId;
	private static String verificationCardSetId;
	private static String firstRequestUUID;

	@Value("${nodeID}")
	private int nodeId;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@SpyBean
	private ElectionContextProcessor electionContextProcessor;

	@SpyBean
	private CommandService commandService;

	@SpyBean
	private ElectionContextService electionContextService;

	@MockBean
	private SignatureKeystore<Alias> signatureKeystoreService;

	@BeforeAll
	static void setUpAll(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final VerificationCardSetService verificationCardSetService,
			@Autowired
			final VerificationCardService verificationCardService) throws IOException, URISyntaxException {

		electionEventId = "e3e3c2fd8a16489291c5c24e7b74b26e";
		verificationCardSetId = "e77dbe3c70874ea584c490a0c6ac0ca4";
		saveInDatabase(electionEventId, verificationCardSetId, electionEventService, verificationCardSetService, verificationCardService);

		final String otherElectionEventId = "1821675c52bc996ffb4e80fa148928ff";
		final String otherVerificationCardSetId = "0e7b8bf2e03e07696c8d1a741866e7c8";
		saveInDatabase(otherElectionEventId, otherVerificationCardSetId, electionEventService, verificationCardSetService, verificationCardService);

		// Request payload.
		final Path electionContextPayloadPath = Paths.get(Objects.requireNonNull(
				ElectionContextProcessorIT.class.getResource("/configuration/electioncontext/election-event-context-payload.json")).toURI());

		electionContextPayloadBytes = Files.readAllBytes(electionContextPayloadPath);

		// Invalid request payload.
		final Path invalidElectionContextPayloadPath = Paths.get(Objects.requireNonNull(
				ElectionContextProcessorIT.class.getResource("/configuration/electioncontext/invalid-election-event-context-payload.json")).toURI());

		invalidElectionContextPayloadBytes = Files.readAllBytes(invalidElectionContextPayloadPath);

		// UUID of the first request received.
		firstRequestUUID = UUID.randomUUID().toString();
	}

	@AfterAll
	static void cleanUp(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {

		testDatabaseCleanUpService.cleanUp();
	}

	@Test
	@Order(0)
	@DisplayName("a request for the first time saves ElectionEventContext")
	void firstTimeCommand() throws IOException, SignatureException {
		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);

		// Send to request queue the ElectionContextPayload.
		final MessageProperties messageProperties = new MessageProperties();
		final String correlationId = firstRequestUUID;
		messageProperties.setCorrelationId(correlationId);

		final Message message = new Message(electionContextPayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, ELECTION_CONTEXT_REQUEST_QUEUE, message);

		// Verifications.
		final Message responseMessage = rabbitTemplate.receive(ELECTION_CONTEXT_RESPONSE_QUEUE, 5000);
		assertNotNull(responseMessage);
		assertEquals(correlationId, responseMessage.getMessageProperties().getCorrelationId());

		verify(electionContextProcessor, after(5000).times(1)).onMessage(any());
		verify(electionContextService, times(1)).save(any());
		verify(signatureKeystoreService, times(1)).verifySignature(any(), any(), any(), any());

		final CommandId commandId =
				CommandId.builder()
						.contextId(electionEventId)
						.context(Context.CONFIGURATION_ELECTION_CONTEXT.toString())
						.correlationId(correlationId)
						.nodeId(nodeId)
						.build();
		final Optional<Command> command = commandService.findIdenticalCommand(commandId);
		assertTrue(command.isPresent());
		assertNotNull(command.get().getResponsePayload());
	}

	@Test
	@Order(1)
	@DisplayName("an identical command does not save request/response and sends previous response")
	void sendPreviousResponseWithIdenticalCommand() throws IOException, SignatureException {
		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);

		// Send to request queue the ElectionContextPayload.
		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(firstRequestUUID);

		final Message message = new Message(electionContextPayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, ELECTION_CONTEXT_REQUEST_QUEUE, message);

		// Verifications.
		final Message responseMessage = rabbitTemplate.receive(ELECTION_CONTEXT_RESPONSE_QUEUE, 5000);
		assertNotNull(responseMessage);
		assertEquals(firstRequestUUID, responseMessage.getMessageProperties().getCorrelationId());

		verify(signatureKeystoreService, times(1)).verifySignature(any(), any(), any(), any());
		verify(commandService, times(0)).saveRequest(any(), any());
		verify(commandService, times(0)).saveResponse(any(), any());
		verify(electionContextProcessor, after(5000).times(1)).onMessage(any());
		verify(electionContextService, times(0)).save(any());
	}

	@Test
	@Order(1)
	@DisplayName("a payload with invalid signature does not save request/response and sends null response")
	void sendNullResponseWithInvalidSignature() throws IOException, SignatureException {
		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(false);

		// Send to request queue the ElectionContextPayload.
		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(UUID.randomUUID().toString());

		final Message message = new Message(electionContextPayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, ELECTION_CONTEXT_REQUEST_QUEUE, message);

		// Verifications.
		final Message responseMessage = rabbitTemplate.receive(ELECTION_CONTEXT_RESPONSE_QUEUE, 5000);
		assertNull(responseMessage);

		verify(signatureKeystoreService, times(1)).verifySignature(any(), any(), any(), any());
		verify(commandService, times(0)).saveRequest(any(), any());
		verify(commandService, times(0)).saveResponse(any(), any());
		verify(electionContextProcessor, after(5000).times(1)).onMessage(any());
		verify(electionContextService, times(0)).save(any());
	}

	@Test
	@Order(2)
	@DisplayName("a payload with invalid number of verification card IDs does not save request/response and sends null response")
	void sendNullResponseWithElectionEventContext() throws IOException, SignatureException {
		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);

		// Send to request queue the ElectionContextPayload.
		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(UUID.randomUUID().toString());

		final Message message = new Message(invalidElectionContextPayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, ELECTION_CONTEXT_REQUEST_QUEUE, message);

		// Verifications.
		final Message responseMessage = rabbitTemplate.receive(ELECTION_CONTEXT_RESPONSE_QUEUE, 5000);
		assertNull(responseMessage);

		verify(signatureKeystoreService, times(1)).verifySignature(any(), any(), any(), any());
		verify(commandService, times(0)).saveRequest(any(), any());
		verify(commandService, times(0)).saveResponse(any(), any());
		verify(electionContextProcessor, after(5000).times(1)).onMessage(any());
		verify(electionContextService, times(0)).save(any());
	}

	private static void saveInDatabase(final String electionEventId, final String verificationCardSetId,
			final ElectionEventService electionEventService, final VerificationCardSetService verificationCardSetService,
			final VerificationCardService verificationCardService) {
		final ElectionEventEntity savedElectionEventEntity = electionEventService.save(electionEventId, GroupTestData.getGqGroup());
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId,
				savedElectionEventEntity);
		verificationCardSetEntity.setPartialChoiceReturnCodesAllowList(Collections.emptyList());
		verificationCardSetEntity.setCombinedCorrectnessInformation(new CombinedCorrectnessInformation(Collections.emptyList()));
		verificationCardSetService.save(verificationCardSetEntity);
		for (int i = 0; i < 10; i++) {
			final VerificationCard verificationCard = new VerificationCard(genValidUUID(), verificationCardSetId,
					new ElGamalMultiRecipientPublicKey(List.of(GroupTestData.getGqGroup().getGenerator())));
			verificationCardService.save(verificationCard);
		}
	}

	private static String genValidUUID() {
		return RANDOM.genRandomBase16String(32).toLowerCase(Locale.ROOT);
	}
}
