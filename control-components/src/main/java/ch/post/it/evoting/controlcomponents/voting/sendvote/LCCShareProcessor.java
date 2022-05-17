/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LCC_SHARE_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LCC_SHARE_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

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
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.LongReturnCodesShare;
import ch.post.it.evoting.domain.voting.LongReturnCodesSharePayload;
import ch.post.it.evoting.domain.voting.sendvote.CombinedPartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCCPayload;

/**
 * Consumes the messages asking for the Long Choice Return Codes Share.
 */
@Service
public class LCCShareProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(LCCShareProcessor.class);

	private final CommandService commandService;
	private final RabbitTemplate rabbitTemplate;
	private final LCCShareService lccShareService;
	private final ObjectMapper objectMapper;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;
	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public LCCShareProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final LCCShareService lccShareService,
			final CommandService commandService,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SignatureKeystoreService<Alias> signatureKeystoreService) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.lccShareService = lccShareService;
		this.commandService = commandService;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", CREATE_LCC_SHARE_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = CREATE_LCC_SHARE_REQUEST_PATTERN + "${nodeID}", id = ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
			+ ".voting.createLccShare.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null.");

		// Deserialize message.
		final byte[] messageBytes = message.getBody();
		final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPartiallyDecryptedEncryptedPCCPayload = objectMapper.readValue(messageBytes,
				CombinedPartiallyDecryptedEncryptedPCCPayload.class);

		// Verify payload signature and consistency.
		verifyPayload(combinedPartiallyDecryptedEncryptedPCCPayload);

		// Construct request command.
		final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads = combinedPartiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCCPayloads();
		final ContextIds contextIds = partiallyDecryptedEncryptedPCCPayloads.get(0).getPartiallyDecryptedEncryptedPCC().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		LOGGER.info("Received LCC share request. [contextId: {}, correlationId: {}, nodeId: {}]", contextId, correlationId, nodeId);

		final ExactlyOnceCommand createLCCShareInput = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LCC_SHARE.toString())
				.setTask(() -> generateLongReturnCodesSharePayload(combinedPartiallyDecryptedEncryptedPCCPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(createLCCShareInput);
		LOGGER.debug("LCC share task successfully processed. [contextId: {}]", electionEventId);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("LCC share response sent. [contextIds: {}]", contextIds);
	}

	private void verifyPayload(final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPartiallyDecryptedEncryptedPCCPayload)
			throws IOException {

		final ContextIds contextIds = combinedPartiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCCPayloads().get(0)
				.getPartiallyDecryptedEncryptedPCC().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		// Verify signature of the received PartiallyDecryptedEncryptedPCCPayloads.
		combinedPartiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCCPayloads().forEach(this::verifySignature);

		// Retrieve the partially decrypted encrypted PCC previously computed.
		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		final CommandId commandId = CommandId.builder()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC.toString())
				.nodeId(nodeId)
				.build();
		final List<Command> command = commandService.findSemanticallyIdenticalCommand(commandId);
		checkState(command.size() == 1,
				"There was a problem with exactly once processing, multiple semantically identical partial decrypt PCC were saved. "
						+ "[contextId: {}, nodeId: {}]", contextId, nodeId);
		final PartiallyDecryptedEncryptedPCC previouslyComputedPCCPayload = objectMapper.readValue(command.get(0).getResponsePayload(),
						PartiallyDecryptedEncryptedPCCPayload.class)
				.getPartiallyDecryptedEncryptedPCC();

		// Get the partially decrypted encrypted PCC corresponding to this node id.
		final PartiallyDecryptedEncryptedPCCPayload receivedPCCPayload = combinedPartiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCCPayloads()
				.stream().filter(payload -> payload.getPartiallyDecryptedEncryptedPCC().getNodeId() == nodeId)
				.findAny() // Uniqueness ensured by the combined payload.
				.orElseThrow(() -> new IllegalStateException("The combined payload does not contain payload for this node id."));

		// Check that they are equal.
		if (!previouslyComputedPCCPayload.equals(receivedPCCPayload.getPartiallyDecryptedEncryptedPCC())) {
			throw new IllegalStateException("The received partially decrypted encrypted PCC is not equal to the previously computed one.");
		}
	}

	private void verifySignature(final PartiallyDecryptedEncryptedPCCPayload payload) {
		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = payload.getPartiallyDecryptedEncryptedPCC();
		final ContextIds contextIds = partiallyDecryptedEncryptedPCC.getContextIds();
		final int otherNodeId = partiallyDecryptedEncryptedPCC.getNodeId();
		final boolean signatureValid;
		try {
			signatureValid = signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(otherNodeId), payload,
					ChannelSecurityContextData.partialDecrypt(otherNodeId, contextIds.getElectionEventId(),
							contextIds.getVerificationCardSetId(), contextIds.getVerificationCardId()),
					payload.getSignature().getSignatureContents());
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not verify the signature of the partially decrypted encrypted PCC payload. [contextIds: %s]", contextIds));
		}
		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(PartiallyDecryptedEncryptedPCCPayload.class, String.format("[contextIds: %s]", contextIds));
		}
	}

	private byte[] generateLongReturnCodesSharePayload(final CombinedPartiallyDecryptedEncryptedPCCPayload input) {
		final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads = input.getPartiallyDecryptedEncryptedPCCPayloads();
		final ContextIds contextIds = partiallyDecryptedEncryptedPCCPayloads.get(0).getPartiallyDecryptedEncryptedPCC().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final GqGroup gqGroup = partiallyDecryptedEncryptedPCCPayloads.get(0).getEncryptionGroup();

		// Perform LCC share computation.
		final LongReturnCodesShare longReturnCodesShare = lccShareService.computeLCCShares(partiallyDecryptedEncryptedPCCPayloads);
		LOGGER.info("Successfully generated the Long Choice Return Codes Share. [contextIds: {}]", contextIds);

		// Create and sign response payload.
		final LongReturnCodesSharePayload payload = new LongReturnCodesSharePayload(gqGroup, longReturnCodesShare);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload,
					ChannelSecurityContextData.lccShare(nodeId, electionEventId, longReturnCodesShare.getVerificationCardSetId(),
							longReturnCodesShare.getVerificationCardId()));
			payload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

			LOGGER.info("Successfully signed Long Return Codes Share payload. [contextIds: {}]", contextIds);

			return objectMapper.writeValueAsBytes(payload);
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Could not sign payload. [contextIds: %s]", electionEventId));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(String.format("Could not serialize long return codes share payload. [contextIds: %s]", contextIds), e);
		}
	}
}
