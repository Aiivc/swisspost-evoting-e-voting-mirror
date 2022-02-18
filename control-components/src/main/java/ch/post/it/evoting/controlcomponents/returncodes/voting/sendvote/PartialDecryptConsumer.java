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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.payloadsignature.CryptolibPayloadSignatureService;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.returncodes.EncryptedVerifiableVotePayload;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCCPayload;

/**
 * Consumes the messages asking for the partial decryption of the encrypted Partial Choice Return Codes.
 */
@Service
public class PartialDecryptConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartialDecryptConsumer.class);
	private static final String REQUEST_QUEUE_PATTERN = "voting.return-codes.PartialDecryptPCCRequest";
	private static final String RESPONSE_QUEUE_PATTERN = "voting.return-codes.PartialDecryptPCCResponse";

	private final HashService hashService;
	private final KeysManager keysManager;
	private final ObjectMapper objectMapper;
	private final CommandService commandService;
	private final RabbitTemplate rabbitTemplate;
	private final PartialDecryptService partialDecryptService;
	private final ElectionSigningKeysService electionSigningKeysService;
	private final CryptolibPayloadSignatureService cryptolibPayloadSignatureService;

	private String responseQueue;
	private String requestQueue;

	@Value("${nodeID}")
	private int nodeId;

	public PartialDecryptConsumer(
			final HashService hashService,
			final KeysManager keysManager,
			final ObjectMapper objectMapper,
			final CommandService commandService,
			final RabbitTemplate rabbitTemplate,
			final PartialDecryptService partialDecryptService,
			final ElectionSigningKeysService electionSigningKeysService,
			final CryptolibPayloadSignatureService cryptolibPayloadSignatureService) {
		this.hashService = hashService;
		this.keysManager = keysManager;
		this.objectMapper = objectMapper;
		this.commandService = commandService;
		this.rabbitTemplate = rabbitTemplate;
		this.partialDecryptService = partialDecryptService;
		this.electionSigningKeysService = electionSigningKeysService;
		this.cryptolibPayloadSignatureService = cryptolibPayloadSignatureService;
	}

	@PostConstruct
	public void initQueues() {
		requestQueue = String.join(".", Arrays.asList(REQUEST_QUEUE_PATTERN, String.valueOf(nodeId)));
		responseQueue = String.join(".", Arrays.asList(RESPONSE_QUEUE_PATTERN, String.valueOf(nodeId)));
	}

	@Transactional
	@RabbitListener(queues = "#{partialDecryptConsumer.requestQueue}", id = ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
			+ ".verification.decryption.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException, KeyManagementException, PayloadSignatureException, GeneralCryptoLibException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null.");

		// Deserialize message.
		final byte[] messageBytes = message.getBody();
		final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload = objectMapper.readValue(messageBytes,
				EncryptedVerifiableVotePayload.class);

		// Verify payload signature and consistency.
		verifyPayload(encryptedVerifiableVotePayload);

		// Construct request command.
		final ContextIds contextIds = encryptedVerifiableVotePayload.getEncryptedVerifiableVote().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		LOGGER.info("Received partial decrypt request. [contextId: {}, correlationId: {}, nodeId: {}]", contextId, correlationId, nodeId);

		final CommandId commandId = new CommandId()
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC.toString())
				.setCorrelationId(correlationId)
				.setNodeId(nodeId)
				.createCommandId();

		// Check if the partial decryption was already computed for this request.
		final Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandId);
		if (identicalCommand.isPresent()) {
			final byte[] requestPayload = identicalCommand.get().getRequestPayload();
			// Check if the identical command request payload is the same as the new request payload.
			if (Arrays.equals(messageBytes, requestPayload)) {
				LOGGER.info("Partial decryption previously computed. [contextId: {}]", contextId);
				sendResponse(correlationId, identicalCommand.get().getResponsePayload(), true);
				LOGGER.info("Partial decryption previous response sent. [contextIds: {}]", contextIds);
			} else {
				final String errorMessage = String.format("Partial decryption previously computed but for different request payload. [contextId: %s]",
						contextId);
				LOGGER.error(errorMessage);
				throw new AmqpRejectAndDontRequeueException(errorMessage);
			}
			return;
		}
		// The command is new, save it.
		commandService.saveRequest(commandId, messageBytes);
		LOGGER.debug("New command saved. [contextId: {}]", contextId);

		// Perform the partial decryption and create response payload.
		final PartiallyDecryptedEncryptedPCCPayload responsePayload = generatePartiallyDecryptedEncryptedPayload(
				encryptedVerifiableVotePayload.getEncryptedVerifiableVote(), encryptedVerifiableVotePayload.getRequestId());

		// Create and send response message.
		final byte[] payloadBytes = objectMapper.writeValueAsBytes(responsePayload);

		commandService.saveResponse(commandId, payloadBytes);
		sendResponse(correlationId, payloadBytes, false);
		LOGGER.info("Partial decryption response sent. [contextIds: {}]", contextIds);
	}

	/**
	 * Used by Spring to inject the queues property in @RabbitListener on the {@link #onMessage} method. The injection does not work without getter
	 * when the listener is also annotated with @Transactional.
	 */
	public String getRequestQueue() {
		return requestQueue;
	}

	private void verifyPayload(final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload) throws KeyManagementException {

		final ContextIds contextIds = encryptedVerifiableVotePayload.getEncryptedVerifiableVote().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();

		// Verify signature.
		// Currently, the EncryptedVerifiableVote is not signed (empty signature) because the voting-server does not have a signing key.
		final CryptoPrimitivesPayloadSignature signature = encryptedVerifiableVotePayload.getSignature();
		if (signature == null) {
			throw new IllegalArgumentException(
					String.format("The EncryptedVerifiableVotePayload signature is invalid. [contextIds: %s]", contextIds));
		}

		// Verify consistency.
		final ElGamalEncryptionParameters encryptionParameters = keysManager.getEncryptionParameters(electionEventId, verificationCardSetId);
		final GqGroup ccGqGroup = new GqGroup(encryptionParameters.getP(), encryptionParameters.getQ(), encryptionParameters.getG());

		if (!encryptedVerifiableVotePayload.getEncryptionGroup().equals(ccGqGroup)) {
			throw new IllegalArgumentException(
					String.format("The payload's group is different from the control-component's group. [contextIds: %s]", contextIds));
		}
	}

	private PartiallyDecryptedEncryptedPCCPayload generatePartiallyDecryptedEncryptedPayload(final EncryptedVerifiableVote encryptedVerifiableVote,
			final String requestId) throws KeyManagementException, PayloadSignatureException, GeneralCryptoLibException, JsonProcessingException {

		final ContextIds contextIds = encryptedVerifiableVote.getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final GqGroup gqGroup = encryptedVerifiableVote.getEncryptedVote().getGroup();

		// Perform partial decryption.
		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = partialDecryptService.performPartialDecrypt(encryptedVerifiableVote);

		// Create and sign response payload.
		final PartiallyDecryptedEncryptedPCCPayload payload = new PartiallyDecryptedEncryptedPCCPayload(gqGroup, partiallyDecryptedEncryptedPCC,
				requestId);

		final byte[] payloadHash = hashService.recursiveHash(payload);
		final PrivateKey signingKey = electionSigningKeysService.getElectionSigningPrivateKey(electionEventId);
		final X509Certificate[] certificateChain = electionSigningKeysService.getElectionSigningCertificateChain(electionEventId);

		final CryptoPrimitivesPayloadSignature signature = cryptolibPayloadSignatureService.sign(payloadHash, signingKey, certificateChain);
		payload.setSignature(signature);
		LOGGER.info("Successfully signed partially decrypted encrypted pcc payload. [contextIds: {}]", contextIds);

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
