/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;
import java.util.Arrays;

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
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKeyPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesSharePayload;

/**
 * Consumes the messages asking for the Long Vote Cast Return Codes Share.
 */
@Service
public class LVCCShareProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(LVCCShareProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final ElectionEventService electionEventService;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	LVCCShareProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService,
			final ElectionEventService electionEventService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SignatureKeystoreService<Alias> signatureKeystoreService) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.longVoteCastReturnCodesShareService = longVoteCastReturnCodesShareService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.electionEventService = electionEventService;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", CREATE_LVCC_SHARE_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = CREATE_LVCC_SHARE_REQUEST_PATTERN + "${nodeID}", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null");

		final byte[] messageBytes = message.getBody();
		final ConfirmationKeyPayload confirmationKeyPayload = objectMapper.readValue(messageBytes, ConfirmationKeyPayload.class);

		LOGGER.info("Received LVCC share request. [correlationId: {}, nodeId {}]", correlationId, nodeId);

		verifyPayloadSignature(confirmationKeyPayload);
		verifyPayloadConsistency(confirmationKeyPayload);

		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId, correlationId));

		LOGGER.info("Received create LVCC share request. [contextId: {}, correlationId: {}, nodeId {}]", contextId, correlationId, nodeId);

		// Compute the Long Vote Cast Return Code shares.
		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE.toString())
				.setTask(() -> generateLongVoteCastReturnCodesSharePayload(confirmationKeyPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("Create LVCC shares response sent. [contextIds: {}]", contextIds);
	}

	private void verifyPayloadSignature(final ConfirmationKeyPayload confirmationKeyPayload) {
		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final boolean signatureValid;

		LOGGER.info("Verifying payload signature [contextIds: {}]", contextIds);

		try {
			signatureValid = signatureKeystoreService.verifySignature(
					Alias.VOTING_SERVER,
					confirmationKeyPayload,
					ChannelSecurityContextData.confirmationKey(electionEventId, verificationCardSetId, verificationCardId),
					confirmationKeyPayload.getSignature().getSignatureContents());

		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Couldn't verify the %s signature.", ConfirmationKeyPayload.class.getSimpleName()), e);
		}

		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(ConfirmationKeyPayload.class, String.format("[contextIds: %s]", contextIds));
		}
	}

	private void verifyPayloadConsistency(final ConfirmationKeyPayload confirmationKeyPayload) {
		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();

		final GqGroup ccGqGroup = electionEventService.getEncryptionGroup(electionEventId);

		if (!ccGqGroup.equals(confirmationKeyPayload.getEncryptionGroup())) {
			throw new IllegalStateException(String.format(
					"The confirmation key payload's group is different from the control-component's group. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId));
		}
	}

	private byte[] generateLongVoteCastReturnCodesSharePayload(final ConfirmationKeyPayload confirmationKeyPayload) {
		final ConfirmationKey confirmationKey = confirmationKeyPayload.getConfirmationKey();
		final ContextIds contextIds = confirmationKey.contextIds();
		final String electionEventId = contextIds.electionEventId();
		final GqGroup gqGroup = confirmationKey.element().getGroup();
		final String requestId = confirmationKeyPayload.getRequestId();

		// Compute the LVCC shares.
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = longVoteCastReturnCodesShareService.computeLVCCShare(confirmationKey);
		LOGGER.info("Successfully generated the Long Vote Cast Return Codes Share. [contextIds: {}]", contextIds);

		final LongVoteCastReturnCodesSharePayload payload = new LongVoteCastReturnCodesSharePayload(gqGroup, longVoteCastReturnCodesShare, requestId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload,
					ChannelSecurityContextData.lvccShare(nodeId, electionEventId, longVoteCastReturnCodesShare.verificationCardSetId(),
							longVoteCastReturnCodesShare.verificationCardId()));
			payload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

			LOGGER.info("Successfully signed Long Return Codes Share payload. [contextIds: {}]", contextIds);

			return objectMapper.writeValueAsBytes(payload);

		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Could not sign payload. [contextIds: %s]", contextIds), e);

		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Could not serialize long return codes share payload", e);
		}
	}
}
