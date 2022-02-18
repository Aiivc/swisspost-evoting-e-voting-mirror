/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.payloadsignature.CryptolibPayloadSignatureService;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandRepository;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.domain.election.model.messaging.PayloadVerificationException;
import ch.post.it.evoting.domain.returncodes.CombinedPartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesShare;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesSharePayload;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCCPayload;

/**
 * Consumes the messages asking for the Long Choice Return Codes Share.
 */
@Service
public class LCCShareConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(LCCShareConsumer.class);

	private static final String REQUEST_QUEUE_PATTERN = "voting.return-codes.CreateLCCShareRequest";
	private static final String RESPONSE_QUEUE_PATTERN = "voting.return-codes.CreateLCCShareResponse";

	private final HashService hashService;
	private final KeysManager keysManager;
	private final ObjectMapper objectMapper;
	private final CommandService commandService;
	private final CommandRepository commandRepository;
	private final RabbitTemplate rabbitTemplate;
	private final LCCShareService lccShareService;
	private final ElectionSigningKeysService electionSigningKeysService;
	private final CryptolibPayloadSignatureService cryptolibPayloadSignatureService;

	private String requestQueue;
	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public LCCShareConsumer(
			final HashService hashService,
			final KeysManager keysManager,
			final ObjectMapper objectMapper,
			final CommandService commandService,
			final RabbitTemplate rabbitTemplate,
			final LCCShareService lccShareService,
			final CommandRepository commandRepository,
			final ElectionSigningKeysService electionSigningKeysService,
			final CryptolibPayloadSignatureService cryptolibPayloadSignatureService) {
		this.hashService = hashService;
		this.keysManager = keysManager;
		this.objectMapper = objectMapper;
		this.commandService = commandService;
		this.rabbitTemplate = rabbitTemplate;
		this.lccShareService = lccShareService;
		this.commandRepository = commandRepository;
		this.electionSigningKeysService = electionSigningKeysService;
		this.cryptolibPayloadSignatureService = cryptolibPayloadSignatureService;
	}

	@PostConstruct
	public void initQueues() {
		requestQueue = String.join(".", Arrays.asList(REQUEST_QUEUE_PATTERN, String.valueOf(nodeId)));
		responseQueue = String.join(".", Arrays.asList(RESPONSE_QUEUE_PATTERN, String.valueOf(nodeId)));
	}

	@Transactional
	@RabbitListener(queues = "#{LCCShareConsumer.requestQueue}", id = ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
			+ ".voting.createLccShare.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException, KeyManagementException, PayloadSignatureException, PayloadVerificationException {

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

		final CommandId commandId = new CommandId()
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LCC_SHARE.toString())
				.setCorrelationId(correlationId)
				.setNodeId(nodeId)
				.createCommandId();

		// Check if the LCC shares were already computed for this request.
		final Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandId);
		if (identicalCommand.isPresent()) {
			final byte[] requestPayload = identicalCommand.get().getRequestPayload();
			// Check if the identical command request payload is the same as the new request payload.
			if (Arrays.equals(messageBytes, requestPayload)) {
				LOGGER.info("LCC share previously computed. [contextId: {}]", contextId);
				sendResponse(correlationId, identicalCommand.get().getResponsePayload(), true);
				LOGGER.info("LCC share previous response sent. [contextIds: {}]", contextIds);
			} else {
				final String errorMessage = String.format("LCC share previously computed but for different request payload. [contextId: %s]",
						contextId);
				LOGGER.error(errorMessage);
				throw new AmqpRejectAndDontRequeueException(errorMessage);
			}
			return;
		}
		// The command is new, save it.
		commandService.saveRequest(commandId, messageBytes);
		LOGGER.debug("New command saved. [contextId: {}]", contextId);

		// Perform the decryption, creation of shares and creation response payload.
		final LongReturnCodesSharePayload responsePayload = generateLongReturnCodesSharePayload(partiallyDecryptedEncryptedPCCPayloads,
				contextIds);

		// Create and send response message.
		final byte[] payloadBytes = objectMapper.writeValueAsBytes(responsePayload);

		commandService.saveResponse(commandId, payloadBytes);
		sendResponse(correlationId, payloadBytes, false);
		LOGGER.info("LCC share response sent. [contextIds: {}]", contextIds);
	}

	/**
	 * Used by Spring to inject the queues property in @RabbitListener on the {@link #onMessage} method. The injection does not work without getter
	 * when the listener is also annotated with @Transactional.
	 */
	public String getRequestQueue() {
		return requestQueue;
	}

	private void verifyPayload(final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPartiallyDecryptedEncryptedPCCPayload)
			throws IOException, PayloadVerificationException {

		final ContextIds contextIds = combinedPartiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCCPayloads().get(0)
				.getPartiallyDecryptedEncryptedPCC().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		// Verify signature of combined payload.
		// Currently, we do not have a signing key in the vote-verification.
		final CryptoPrimitivesPayloadSignature signature = combinedPartiallyDecryptedEncryptedPCCPayload.getSignature();
		if (signature == null) {
			throw new InvalidPayloadSignatureException(CombinedPartiallyDecryptedEncryptedPCCPayload.class,
					String.format("[contextIds: %s]", contextIds));
		}

		// Verify consistency.

		// Retrieve the partially decrypted encrypted PCC previously computed.
		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		final Optional<Command> command = commandRepository.findByContextIdAndContextAndNodeId(contextId,
				Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC.toString(), nodeId);
		final PartiallyDecryptedEncryptedPCC previouslyComputedPCCPayload = objectMapper.readValue(command
						.orElseThrow(() -> new IllegalStateException(String.format("Command not found. [contextIds: %s]", contextIds)))
						.getResponsePayload(), PartiallyDecryptedEncryptedPCCPayload.class)
				.getPartiallyDecryptedEncryptedPCC();

		// Get the partially decrypted encrypted PCC corresponding to this node id.
		final PartiallyDecryptedEncryptedPCCPayload receivedPCCPayload = combinedPartiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCCPayloads()
				.stream()
				.filter(payload -> payload.getPartiallyDecryptedEncryptedPCC().getNodeId() == nodeId)
				.findAny() // Uniqueness ensured by the combined payload.
				.orElseThrow(() -> new IllegalStateException("The combined payload does not contain payload for this node id."));

		// Check that they are equal.
		if (!previouslyComputedPCCPayload.equals(receivedPCCPayload.getPartiallyDecryptedEncryptedPCC())) {
			throw new IllegalStateException("The received partially decrypted encrypted PCC is not equal to the previously computed one.");
		}

		// Verify signature of the received PartiallyDecryptedEncryptedPCCPayload.
		final X509Certificate platformCACertificate = keysManager.getPlatformCACertificate();
		final byte[] receivedPayloadHash = hashService.recursiveHash(receivedPCCPayload);
		final boolean signatureValid = cryptolibPayloadSignatureService.verify(receivedPCCPayload.getSignature(), platformCACertificate,
				receivedPayloadHash);

		if (!signatureValid) {
			throw new InvalidPayloadSignatureException(PartiallyDecryptedEncryptedPCCPayload.class, String.format("[contextIds: %s]", contextIds));
		}

	}

	private LongReturnCodesSharePayload generateLongReturnCodesSharePayload(
			final List<PartiallyDecryptedEncryptedPCCPayload> partiallyDecryptedEncryptedPCCPayloads, final ContextIds contextIds)
			throws KeyManagementException, PayloadSignatureException, IOException {

		final String electionEventId = contextIds.getElectionEventId();
		final GqGroup gqGroup = partiallyDecryptedEncryptedPCCPayloads.get(0).getEncryptionGroup();

		// Perform LCC share computation.
		final LongReturnCodesShare longReturnCodesShare = lccShareService.computeLCCShares(partiallyDecryptedEncryptedPCCPayloads);

		// Create and sign response payload.
		final LongReturnCodesSharePayload payload = new LongReturnCodesSharePayload(gqGroup, longReturnCodesShare);

		final byte[] payloadHash = hashService.recursiveHash(payload);
		final PrivateKey signingKey = electionSigningKeysService.getElectionSigningPrivateKey(electionEventId);
		final X509Certificate[] certificateChain = electionSigningKeysService.getElectionSigningCertificateChain(electionEventId);

		final CryptoPrimitivesPayloadSignature signature = cryptolibPayloadSignatureService.sign(payloadHash, signingKey, certificateChain);
		payload.setSignature(signature);
		LOGGER.info("Successfully signed Long Return Codes Share payload. [contextIds: {}]", contextIds);

		return payload;
	}

	private void sendResponse(final String correlationId, final byte[] payloadBytes, final boolean replay) {
		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(correlationId);
		if (replay) {
			messageProperties.setHeader("replay", true);
		}

		final Message message = new Message(payloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, message);
	}

}
