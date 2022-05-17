/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;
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
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListResponsePayload;

@Service
public class LongVoteCastReturnCodesAllowListProcessor {

	public static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final VerificationCardSetService verificationCardSetService;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public LongVoteCastReturnCodesAllowListProcessor(final ObjectMapper objectMapper, final RabbitTemplate rabbitTemplate,
			final VerificationCardSetService verificationCardSetService, final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SignatureKeystoreService<Alias> signatureKeystoreService) {

		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.verificationCardSetService = verificationCardSetService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST_REQUEST_PATTERN + "${nodeID}", id =
			ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
					+ ".setup-voting.longVoteCastReturnCodesAllowList.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {
		checkNotNull(message);
		checkNotNull(message.getMessageProperties());

		final String correlationId = checkNotNull(message.getMessageProperties().getCorrelationId());
		final byte[] messageBytes = checkNotNull(message.getBody());

		final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload = objectMapper.readValue(messageBytes,
				LongVoteCastReturnCodesAllowListPayload.class);

		final String electionEventId = longVoteCastReturnCodesAllowListPayload.getElectionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesAllowListPayload.getVerificationCardSetId();
		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId));

		LOGGER.info("Received long vote cast return codes allow list request. [contextId: {}, correlationId: {}]", contextId,
				correlationId);

		verifyPayloadSignature(longVoteCastReturnCodesAllowListPayload);

		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST.toString())
				.setTask(() -> createLongVoteCastReturnCodesAllowListResponse(longVoteCastReturnCodesAllowListPayload))
				.setRequestContent(messageBytes).build();

		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		LOGGER.debug("Long vote cast return codes allow list task successfully processed. [contextId: {}", contextId);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);

		LOGGER.info("Long vote cast return codes allow list response sent. [contextId: {}]", contextId);
	}

	private void verifyPayloadSignature(final LongVoteCastReturnCodesAllowListPayload longVoteCastReturnCodesAllowListPayload) {
		final String electionEventId = longVoteCastReturnCodesAllowListPayload.getElectionEventId();
		final String verificationCardSetId = longVoteCastReturnCodesAllowListPayload.getVerificationCardSetId();
		final CryptoPrimitivesPayloadSignature signature = longVoteCastReturnCodesAllowListPayload.getSignature();

		if (signature == null) {
			throw new IllegalStateException(String.format(
					"The signature of long vote cast return codes allow list payload is null. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId));
		}

		try {
			final boolean isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, longVoteCastReturnCodesAllowListPayload,
					ChannelSecurityContextData.longVoteCastReturnCodesAllowList(electionEventId, verificationCardSetId),
					signature.getSignatureContents());

			if (!isSignatureValid) {
				throw new InvalidPayloadSignatureException(LongVoteCastReturnCodesAllowListPayload.class,
						String.format("[electionEventId: %s, verificationCardSetId: %s]", electionEventId, verificationCardSetId));
			}
		} catch (SignatureException e) {
			throw new IllegalStateException(String.format(
					"Cannot verify the signature of long vote cast return codes allow list payload. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}

		LOGGER.info(
				"Successfully verified long vote cast return codes allow list payload signature. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);
	}

	private byte[] createLongVoteCastReturnCodesAllowListResponse(final LongVoteCastReturnCodesAllowListPayload longVoteCastCodeAllowListPayload) {
		final String electionEventId = longVoteCastCodeAllowListPayload.getElectionEventId();
		final String verificationCardSetId = longVoteCastCodeAllowListPayload.getVerificationCardSetId();
		final List<String> longVoteCastReturnCodesAllowList = longVoteCastCodeAllowListPayload.getLongVoteCastReturnCodesAllowList();

		verificationCardSetService.setLongVoteCastReturnCodesAllowList(verificationCardSetId, longVoteCastReturnCodesAllowList);

		LOGGER.info("Saved long vote return codes code allow list. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		final LongVoteCastReturnCodesAllowListResponsePayload longVoteCastReturnCodesAllowListResponsePayload =
				new LongVoteCastReturnCodesAllowListResponsePayload(nodeId, electionEventId, verificationCardSetId);

		try {
			return objectMapper.writeValueAsBytes(longVoteCastReturnCodesAllowListResponsePayload);
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException(String.format(
					"Could not serialize long vote cast return codes allow list response payload. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}
	}

}
