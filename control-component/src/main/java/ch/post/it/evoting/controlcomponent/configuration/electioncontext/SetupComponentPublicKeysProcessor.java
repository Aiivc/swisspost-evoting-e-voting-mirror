/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.configuration.electioncontext;

import static ch.post.it.evoting.controlcomponent.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.SETUP_COMPONENT_PUBLIC_KEYS_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.SETUP_COMPONENT_PUBLIC_KEYS_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;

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
import ch.post.it.evoting.controlcomponent.ElectionEventState;
import ch.post.it.evoting.controlcomponent.ElectionEventStateService;
import ch.post.it.evoting.controlcomponent.ExactlyOnceCommand;
import ch.post.it.evoting.controlcomponent.ExactlyOnceCommandExecutor;
import ch.post.it.evoting.controlcomponent.Messages;
import ch.post.it.evoting.controlcomponent.SetupComponentPublicKeysService;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.SetupComponentPublicKeysResponsePayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SetupComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import jakarta.annotation.PostConstruct;

/**
 * Consumes the messages for saving the Setup Component public keys.
 */
@Service
public class SetupComponentPublicKeysProcessor {

	public static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentPublicKeysProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ElectionEventStateService electionEventStateService;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final VerifySetupComponentPublicKeysService verifySetupComponentPublicKeysService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public SetupComponentPublicKeysProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ElectionEventStateService electionEventStateService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final VerifySetupComponentPublicKeysService verifySetupComponentPublicKeysService) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.signatureKeystoreService = signatureKeystoreService;
		this.electionEventStateService = electionEventStateService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.verifySetupComponentPublicKeysService = verifySetupComponentPublicKeysService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", SETUP_COMPONENT_PUBLIC_KEYS_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = SETUP_COMPONENT_PUBLIC_KEYS_REQUEST_PATTERN + "${nodeID}", autoStartup = "false", errorHandler = "exceptionsHandler")
	public void onMessage(final Message message) throws IOException {
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId);

		final byte[] messageBytes = message.getBody();
		final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload = objectMapper.readValue(messageBytes,
				SetupComponentPublicKeysPayload.class);
		verifyPayloadSignature(setupComponentPublicKeysPayload);

		final SetupComponentPublicKeys setupComponentPublicKeys = setupComponentPublicKeysPayload.getSetupComponentPublicKeys();

		final String contextId = setupComponentPublicKeysPayload.getElectionEventId();
		LOGGER.info("Received setup component public keys request. [contextId: {}, correlationId: {}, nodeId: {}]", contextId, correlationId, nodeId);

		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.CONFIGURATION_SETUP_COMPONENT_PUBLIC_KEYS.toString())
				.setTask(() -> createSetupComponentPublicKeysResponse(contextId, setupComponentPublicKeys)).setRequestContent(messageBytes)
				.build();

		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);

		LOGGER.info("Setup component public keys response sent. [contextId: {}, nodeId: {}, correlationId: {}]", contextId, nodeId, correlationId);
	}

	private void verifyPayloadSignature(final SetupComponentPublicKeysPayload setupComponentPublicKeysPayload) {
		final String electionEventId = setupComponentPublicKeysPayload.getElectionEventId();

		final CryptoPrimitivesSignature signature = setupComponentPublicKeysPayload.getSignature();

		checkState(signature != null, "The signature of the setup component public keys payload is null. [electionEventId: %s, nodeId: %s]",
				electionEventId, nodeId);

		final Hashable additionalContextData = ChannelSecurityContextData.setupComponentPublicKeys(electionEventId);

		final boolean isSignatureValid;
		try {
			isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, setupComponentPublicKeysPayload,
					additionalContextData, signature.signatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the setup component public keys payload. [electionEventId: %s, nodeId: %s]",
							electionEventId, nodeId));
		}

		if (!isSignatureValid) {
			throw new InvalidPayloadSignatureException(ElectionEventContextPayload.class,
					String.format("[electionEventId: %s, nodeId: %s]", electionEventId, nodeId));
		}
	}

	private byte[] createSetupComponentPublicKeysResponse(final String electionEventId, final SetupComponentPublicKeys setupComponentPublicKeys) {
		// Validate election event state. Implicitly checks election event existence.
		final ElectionEventState expectedState = ElectionEventState.INITIAL;
		final ElectionEventState electionEventState = electionEventStateService.getElectionEventState(electionEventId);
		checkState(expectedState.equals(electionEventState),
				"The election event is not in the expected state. [electionEventId: %s, nodeId: %s, expected: %s, actual: %s]", electionEventId,
				nodeId, expectedState, electionEventState);

		// Validate and save the Setup Component public keys.
		verifySetupComponentPublicKeysService.verifySetupComponentPublicKeys(electionEventId, setupComponentPublicKeys);
		setupComponentPublicKeysService.save(electionEventId, setupComponentPublicKeys);
		LOGGER.info("Saved setup component public keys. [electionEventId: {}, nodeId: {}]", electionEventId, nodeId);

		// Update election state to CONFIGURED.
		final ElectionEventState configuredState = ElectionEventState.CONFIGURED;
		electionEventStateService.updateElectionEventState(electionEventId, configuredState);
		LOGGER.info("Updated election event state. [electionEventId: {}, nodeId: {}, state: {}]", electionEventId, nodeId, configuredState);

		final SetupComponentPublicKeysResponsePayload setupComponentPublicKeysResponsePayload = new SetupComponentPublicKeysResponsePayload(nodeId,
				electionEventId);
		try {
			return objectMapper.writeValueAsBytes(setupComponentPublicKeysResponsePayload);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Could not serialize setup component public keys response payload. [electionEventId: %s, nodeId: %s]",
							electionEventId, nodeId), e);
		}
	}

}
