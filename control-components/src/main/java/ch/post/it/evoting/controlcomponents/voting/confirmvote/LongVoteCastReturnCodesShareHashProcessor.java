/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_HASH_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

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

import ch.post.it.evoting.controlcomponents.CcrjReturnCodesKeysService;
import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommand;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommandExecutor;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKeyPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShareHashPayload;

@Service
public class LongVoteCastReturnCodesShareHashProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareHashProcessor.class);
	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final ElectionEventService electionEventService;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;
	private final CcrjReturnCodesKeysService ccrjReturnCodesKeysService;
	private final CreateLVCCShareAlgorithm createLVCCShareAlgorithm;
	private final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	LongVoteCastReturnCodesShareHashProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final ElectionEventService electionEventService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SignatureKeystoreService<Alias> signatureKeystoreService,
			final CcrjReturnCodesKeysService ccrjReturnCodesKeysService,
			final CreateLVCCShareAlgorithm createLVCCShareAlgorithm,
			final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.electionEventService = electionEventService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.ccrjReturnCodesKeysService = ccrjReturnCodesKeysService;
		this.createLVCCShareAlgorithm = createLVCCShareAlgorithm;
		this.longVoteCastReturnCodesShareService = longVoteCastReturnCodesShareService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", CREATE_LVCC_SHARE_HASH_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN + "${nodeID}", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null");

		final byte[] messageBytes = message.getBody();
		final ConfirmationKeyPayload confirmationKeyPayload = objectMapper.readValue(messageBytes, ConfirmationKeyPayload.class);

		verifyPayloadSignature(confirmationKeyPayload);
		verifyPayloadConsistency(confirmationKeyPayload);

		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId, correlationId));

		LOGGER.info("Received create LVCC share hash request. [contextId: {}, correlationId: {}, nodeId {}]", contextId, correlationId, nodeId);

		// Compute the Long Vote Cast Return Code shares.
		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH.toString())
				.setTask(() -> generateLongVoteCastReturnCodesShareHashPayload(confirmationKeyPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("Create LVCC share hash response sent. [contextIds: {}]", contextIds);
	}

	private void verifyPayloadSignature(final ConfirmationKeyPayload confirmationKeyPayload) {
		final CryptoPrimitivesPayloadSignature signature = confirmationKeyPayload.getSignature();
		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().contextIds();

		checkState(signature != null, "The signature of confirmation key payload is null. [contextIds: %s]",
				contextIds);

		final Hashable additionalContextData = ChannelSecurityContextData.confirmationKey(contextIds.electionEventId(),
				contextIds.verificationCardSetId(), contextIds.verificationCardId());
		try {
			final boolean isSignatureValid = signatureKeystoreService.verifySignature(Alias.VOTING_SERVER, confirmationKeyPayload,
					additionalContextData, signature.getSignatureContents());

			if (!isSignatureValid) {
				throw new InvalidPayloadSignatureException(ConfirmationKeyPayload.class,
						String.format("The signature of Long Vote Cast Return Codes Share hash response payload is invalid. [contextIds: %s]",
								contextIds));
			}

		} catch (SignatureException e) {
			throw new IllegalStateException(String.format("Unable to verify signature [contextIds: %s]", contextIds), e);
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

	private byte[] generateLongVoteCastReturnCodesShareHashPayload(final ConfirmationKeyPayload confirmationKeyPayload) {
		final ConfirmationKey confirmationKey = confirmationKeyPayload.getConfirmationKey();
		final String requestId = confirmationKeyPayload.getRequestId();
		final ContextIds contextIds = confirmationKey.contextIds();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final GqGroup gqGroup = confirmationKey.element().getGroup();

		// Compute the LVCC share hash.
		final ZqElement secretKey = ccrjReturnCodesKeysService.getCcrjReturnCodesKeys(electionEventId).ccrjReturnCodesGenerationSecretKey();

		// Long Vote Cast Return Code share computation.
		final ReturnCodesNodeContext context = new ReturnCodesNodeContext(nodeId, electionEventId, verificationCardSetId, gqGroup);
		final CreateLVCCShareAlgorithmOutput createLVCCShareAlgorithmOutput = createLVCCShareAlgorithm.createLVCCShare(confirmationKey.element(),
				secretKey, verificationCardId, context);

		LOGGER.info("Successfully generated the Long Vote Cast Return Codes Share. [contextIds: {}]", contextIds);

		longVoteCastReturnCodesShareService.saveLVCCShare(contextIds, createLVCCShareAlgorithmOutput);

		final LongVoteCastReturnCodesShareHashPayload payload = new LongVoteCastReturnCodesShareHashPayload(contextIds, nodeId,
				createLVCCShareAlgorithmOutput.getHashedLongVoteCasteReturnCodeShare(), requestId);

		sign(payload);
		return serialize(payload);
	}

	private byte[] serialize(final LongVoteCastReturnCodesShareHashPayload payload) {
		try {
			return objectMapper.writeValueAsBytes(payload);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Could not serialize long return codes share payload", e);
		}
	}

	private void sign(final LongVoteCastReturnCodesShareHashPayload payload) {
		final ContextIds contextIds = payload.getContextIds();
		final Hashable additionalContextData = ChannelSecurityContextData.hlvcc(nodeId, contextIds.electionEventId(),
				contextIds.verificationCardSetId(), contextIds.verificationCardId());

		final byte[] signature;
		try {
			signature = signatureKeystoreService.generateSignature(payload, additionalContextData);
		} catch (SignatureException e) {
			throw new IllegalStateException(String.format("Couldn't sign payload [contextIds: %s, nodeId: %s]", contextIds, nodeId), e);
		}
		LOGGER.info("Generated signature for Long Return Codes Share payload. [contextIds: {}]", contextIds);
		payload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));
	}

}
