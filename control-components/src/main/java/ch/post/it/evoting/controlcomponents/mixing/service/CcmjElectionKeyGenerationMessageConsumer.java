/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.mixing.service;

import java.io.IOException;
import java.security.KeyManagementException;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.domain.election.model.messaging.SafeStreamDeserializationException;
import ch.post.it.evoting.domain.election.model.messaging.StreamSerializable;
import ch.post.it.evoting.domain.returncodes.KeyCreationDTO;
import ch.post.it.evoting.domain.returncodes.safestream.StreamSerializableObjectReader;
import ch.post.it.evoting.domain.returncodes.safestream.StreamSerializableObjectReaderImpl;
import ch.post.it.evoting.domain.returncodes.safestream.StreamSerializableObjectWriter;
import ch.post.it.evoting.domain.returncodes.safestream.StreamSerializableObjectWriterImpl;

@Service
public class CcmjElectionKeyGenerationMessageConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(CcmjElectionKeyGenerationMessageConsumer.class);
	private static final byte CONTENT_TYPE_STREAM_SERIALIZABLE = 1;

	private final RabbitTemplate rabbitTemplate;
	private final CcmjKeyService ccmjKeyService;

	private final String keyGenerationOutputQueue;

	public CcmjElectionKeyGenerationMessageConsumer(final RabbitTemplate rabbitTemplate, final CcmjKeyService ccmjKeyService,
			@Value("${keyGenerationResponseQueue}")
			final String keyGenerationOutputQueue) {

		this.keyGenerationOutputQueue = keyGenerationOutputQueue;
		this.rabbitTemplate = rabbitTemplate;
		this.ccmjKeyService = ccmjKeyService;
	}

	@RabbitListener(id = ControlComponentsApplicationBootstrap.MIXING_CONTAINER_PREFIX
			+ ".keyGenerationRequestQueue", queues = "${keyGenerationRequestQueue}", autoStartup = "false")
	public void onMessage(final Message message) throws SafeStreamDeserializationException, InterruptedException {

		final byte[] body = message.getBody();
		final StreamSerializableObjectReader<StreamSerializable> reader = new StreamSerializableObjectReaderImpl<>();

		//Skip Content type as we know it's a StreamSerializable
		final StreamSerializable streamSerializable = reader.read(body, 1, body.length);

		final KeyCreationDTO requestDTO = (KeyCreationDTO) streamSerializable;

		final StreamSerializableObjectWriter writer = new StreamSerializableObjectWriterImpl();
		try {
			final KeyCreationDTO keyCreationDTO = ccmjKeyService.getOrGenerateKey(requestDTO);
			LOGGER.info("Generated CCM_j election key.");

			final byte[] returnPayload = writer.write(keyCreationDTO, 1);
			returnPayload[0] = CONTENT_TYPE_STREAM_SERIALIZABLE;

			final CorrelationData correlationData = new CorrelationData(keyCreationDTO.getCorrelationId().toString());
			rabbitTemplate.convertAndSend(keyGenerationOutputQueue, returnPayload, correlationData);
		} catch (final GeneralCryptoLibException | KeyManagementException | IOException | TimeoutException e) {
			LOGGER.error("Failed to send the CCM_j election key generation result.", e);
		}
	}
}
