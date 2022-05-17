/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.GEN_KEYS_CCR_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.GEN_KEYS_CCR_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.KeyManagementException;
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

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommand;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommandExecutor;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.configuration.ControlComponentKeyGenerationRequestPayload;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeysPayload;

@Service
public class KeyGenerationProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeyGenerationProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final KeyGenerationService keyGenerationService;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final ElectionEventService electionEventService;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	@Value("${nodeID}")
	private int nodeId;

	private String responseQueue;

	KeyGenerationProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final KeyGenerationService keyGenerationService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final ElectionEventService electionEventService,
			final SignatureKeystoreService<Alias> signatureKeystoreService) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.keyGenerationService = keyGenerationService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.electionEventService = electionEventService;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", GEN_KEYS_CCR_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = GEN_KEYS_CCR_REQUEST_PATTERN + "${nodeID}", id =
			ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX + ".generation.keygen.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null");

		final byte[] messageBytes = message.getBody();
		final ControlComponentKeyGenerationRequestPayload controlComponentKeyGenerationRequestPayload = objectMapper.readValue(messageBytes,
				ControlComponentKeyGenerationRequestPayload.class);

		final String electionEventId = controlComponentKeyGenerationRequestPayload.getElectionEventId();
		LOGGER.info("Received key generation request. [contextId: {}, correlationId: {}, nodeId {}]", electionEventId, correlationId, nodeId);

		// Process key generation payload.
		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(electionEventId)
				.setContext(Context.CONFIGURATION_RETURN_CODES_GEN_KEYS_CCR.toString())
				.setTask(() -> generateKeysPayload(controlComponentKeyGenerationRequestPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("CCR generation key response sent. [contextIds: {}]", electionEventId);
	}

	private byte[] generateKeysPayload(final ControlComponentKeyGenerationRequestPayload controlComponentKeyGenerationRequestPayload) {
		final String electionEventId = controlComponentKeyGenerationRequestPayload.getElectionEventId();
		final GqGroup encryptionParameters = controlComponentKeyGenerationRequestPayload.getEncryptionParameters();

		// Save the encryption parameters.
		electionEventService.save(electionEventId, controlComponentKeyGenerationRequestPayload.getEncryptionParameters());
		LOGGER.info("Saved encryption parameters. [electionEventId: {}]", electionEventId);

		// Generate ccrj and ccmj keys.
		final ControlComponentPublicKeys controlComponentPublicKeys = keyGenerationService.generateCCKeys(electionEventId, encryptionParameters);
		final ControlComponentPublicKeysPayload controlComponentPublicKeysPayload = new ControlComponentPublicKeysPayload(encryptionParameters,
				electionEventId, controlComponentPublicKeys);

		try {
			keyGenerationService.generateElectionSigningKeys(electionEventId);
		} catch (final KeyManagementException e) {
			throw new IllegalStateException(String.format("Could not retrieve election signing keys. [contextIds: %s]", electionEventId));
		}

		// Create and sign payload.
		try {
			final byte[] signature = signatureKeystoreService.generateSignature(controlComponentPublicKeysPayload,
					ChannelSecurityContextData.onlineCCKeys(nodeId, electionEventId));
			controlComponentPublicKeysPayload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

			LOGGER.info("Successfully signed control component public keys payload. [contextIds: {}]", electionEventId);

			return objectMapper.writeValueAsBytes(controlComponentPublicKeysPayload);

		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Could not sign control component public keys payload. [contextIds: %s]", electionEventId));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Could not serialize control component public keys payload. [contextIds: %s]", electionEventId), e);
		}
	}

}