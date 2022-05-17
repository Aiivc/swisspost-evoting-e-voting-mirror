/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.controlcomponents.tally.mixonline.MixDecryptService.MixDecryptServiceOutput;
import static ch.post.it.evoting.domain.SharedQueue.NEW_ORCHESTRATOR_MIX_DEC_ONLINE_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.NEW_ORCHESTRATOR_MIX_DEC_ONLINE_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;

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
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommand;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommandExecutor;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.MixnetShufflePayload;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineRequestPayload;
import ch.post.it.evoting.domain.tally.MixDecryptOnlineResponsePayload;

@Service
class MixDecryptProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(MixDecryptProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final MixDecryptService mixDecryptService;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	MixDecryptProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final MixDecryptService mixDecryptService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.mixDecryptService = mixDecryptService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", NEW_ORCHESTRATOR_MIX_DEC_ONLINE_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = NEW_ORCHESTRATOR_MIX_DEC_ONLINE_REQUEST_PATTERN + "${nodeID}", id =
			ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX + ".new.mixing", autoStartup = "false", concurrency = "4")
	public void onMessage(final Message message) throws IOException {
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId);

		final byte[] messageBytes = message.getBody();

		final MixDecryptOnlineRequestPayload mixDecryptOnlineRequestPayload = objectMapper.readValue(messageBytes,
				MixDecryptOnlineRequestPayload.class);

		final String electionEventId = mixDecryptOnlineRequestPayload.getElectionEventId();
		final String ballotBoxId = mixDecryptOnlineRequestPayload.getBallotBoxId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, ballotBoxId));
		LOGGER.info("Received mix decrypt request. [contextId: {}, correlationId: {}]", contextId, correlationId);

		final ExactlyOnceCommand exactlyOnceTask = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.MIXING_TALLY_MIX_DEC_ONLINE.toString())
				.setTask(() -> generateMixDecryptOnlineResponsePayload(mixDecryptOnlineRequestPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceTask);
		LOGGER.debug("Mixing task successfully processed. [contextId: {}]", contextId);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("Mix decrypt response sent. [contextId: {}]", contextId);
	}

	private byte[] generateMixDecryptOnlineResponsePayload(final MixDecryptOnlineRequestPayload mixDecryptOnlineRequestPayload) {
		final String electionEventId = mixDecryptOnlineRequestPayload.getElectionEventId();
		final String ballotBoxId = mixDecryptOnlineRequestPayload.getBallotBoxId();
		final String contextId = String.join("-", Arrays.asList(electionEventId, ballotBoxId));
		final List<MixnetShufflePayload> shufflePayloads = mixDecryptOnlineRequestPayload.getShufflePayloads();

		final MixDecryptServiceOutput mixDecryptServiceOutput = mixDecryptService.performMixDecrypt(electionEventId, ballotBoxId, shufflePayloads);

		final MixDecryptOnlineResponsePayload mixDecryptOnlineResponsePayload = new MixDecryptOnlineResponsePayload(
				mixDecryptServiceOutput.getMixnetInitialPayload(), mixDecryptServiceOutput.getMixnetShufflePayload());

		try {
			return objectMapper.writeValueAsBytes(mixDecryptOnlineResponsePayload);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(String.format("Could not to serialize mix decrypt online response payload. [contextId: %s]", contextId),
					e);
		}
	}

}
