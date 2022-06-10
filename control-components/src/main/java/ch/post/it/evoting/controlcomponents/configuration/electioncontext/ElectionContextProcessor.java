/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.ELECTION_CONTEXT_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.ELECTION_CONTEXT_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.controlcomponents.ElectionContextService;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommand;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommandExecutor;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectionContextResponsePayload;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;

/**
 * Consumes the messages asking for the Election Event Context.
 */
@Service
public class ElectionContextProcessor {

	public static final Logger LOGGER = LoggerFactory.getLogger(ElectionContextProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final ElectionContextService electionContextService;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public ElectionContextProcessor(final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final ElectionContextService electionContextService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SignatureKeystoreService<Alias> signatureKeystoreService) {

		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.electionContextService = electionContextService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", ELECTION_CONTEXT_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = ELECTION_CONTEXT_REQUEST_PATTERN + "${nodeID}", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null.");

		final byte[] messageBytes = message.getBody();
		final ElectionEventContextPayload electionEventContextPayload = objectMapper.readValue(messageBytes, ElectionEventContextPayload.class);

		verifyPayloadSignature(electionEventContextPayload);

		final String electionEventId = electionEventContextPayload.getElectionEventContext().getElectionEventId();
		LOGGER.info("Received election event context request. [electionEventId: {}, correlationId: {}, nodeId: {}]", electionEventId, correlationId,
				nodeId);

		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId).setContextId(electionEventId)
				.setContext(Context.CONFIGURATION_ELECTION_CONTEXT.toString())
				.setTask(() -> createElectionContextResponse(electionEventContextPayload.getElectionEventContext())).setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("Election event context response sent. [electionEventId: {}]", electionEventId);
	}

	private void verifyPayloadSignature(final ElectionEventContextPayload electionEventContextPayload) {
		final String electionEventId = electionEventContextPayload.getElectionEventContext().getElectionEventId();
		try {
			final boolean signatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload,
					ChannelSecurityContextData.setupComponentPublicKeys(electionEventId), electionEventContextPayload.getSignature().signatureContents());
			if (!signatureValid) {
				throw new InvalidPayloadSignatureException(ElectionEventContextPayload.class,
						String.format("[electionEventId: %s]", electionEventId));
			}
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the election event context payload. [electionEventId: %s]", electionEventId));
		}
	}

	private byte[] createElectionContextResponse(final ElectionEventContext electionEventContext) {
		final String electionEventId = electionEventContext.getElectionEventId();

		electionContextService.save(electionEventContext);

		LOGGER.info("Saved election event context. [electionEventId: {}]", electionEventId);

		final ElectionContextResponsePayload electionContextResponsePayload = new ElectionContextResponsePayload(nodeId, electionEventId);

		try {
			return objectMapper.writeValueAsBytes(electionContextResponsePayload);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Could not serialize election event context response payload. [electionEventId: %s]", electionEventId), e);
		}
	}

}
