/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.voting.confirmvote;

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

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.payloadsignature.CryptolibPayloadSignatureService;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.domain.returncodes.ConfirmationKey;
import ch.post.it.evoting.domain.returncodes.ConfirmationKeyPayload;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesSharePayload;
import ch.post.it.evoting.domain.returncodes.LongVoteCastReturnCodesShare;

/**
 * Consumes the messages asking for the Long Vote Cast Return Codes Share.
 */
@Service
public class LVCCShareConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(LVCCShareConsumer.class);

	private static final String REQUEST_QUEUE_PATTERN = "voting.return-codes.CreateLVCCShareRequest";
	private static final String RESPONSE_QUEUE_PATTERN = "voting.return-codes.CreateLVCCShareResponse";

	private final ObjectMapper mapper;
	private final KeysManager keysManager;
	private final HashService hashService;
	private final RabbitTemplate rabbitTemplate;
	private final CommandService commandService;
	private final LVCCShareService lvccShareService;
	private final ElectionSigningKeysService electionSigningKeysService;
	private final CryptolibPayloadSignatureService payloadSignatureService;

	private String requestQueue;
	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	LVCCShareConsumer(
			final ObjectMapper mapper,
			final KeysManager keysManager,
			final HashService hashService,
			final RabbitTemplate rabbitTemplate,
			final CommandService commandService,
			final LVCCShareService lvccShareService,
			final ElectionSigningKeysService electionSigningKeysService,
			final CryptolibPayloadSignatureService payloadSignatureService) {
		this.rabbitTemplate = rabbitTemplate;
		this.lvccShareService = lvccShareService;
		this.keysManager = keysManager;
		this.hashService = hashService;
		this.mapper = mapper;
		this.commandService = commandService;
		this.electionSigningKeysService = electionSigningKeysService;
		this.payloadSignatureService = payloadSignatureService;
	}

	@PostConstruct
	public void initQueues() {
		requestQueue = REQUEST_QUEUE_PATTERN.concat(".").concat(String.valueOf(nodeId));
		responseQueue = RESPONSE_QUEUE_PATTERN.concat(".").concat(String.valueOf(nodeId));
	}

	@RabbitListener(queues = "#{LVCCShareConsumer.requestQueue}", id = ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
			+ ".verification.computation.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException, KeyManagementException, PayloadSignatureException {
		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null");

		final byte[] messageBytes = message.getBody();
		final ConfirmationKeyPayload confirmationKeyPayload = mapper.readValue(messageBytes, ConfirmationKeyPayload.class);

		verifyPayloadSignature(confirmationKeyPayload);
		verifyPayloadConsistency(confirmationKeyPayload);

		// Construct request command and save it.
		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		LOGGER.info("Received  create LVCC share request. [contextId: {}, correlationId: {}, nodeId {}]", contextId, correlationId, nodeId);

		final CommandId commandId = new CommandId()
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE.toString())
				.setCorrelationId(correlationId)
				.setNodeId(nodeId)
				.createCommandId();

		// Check if the LVCC share was already created for this request.
		final Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandId);
		if (identicalCommand.isPresent()) {
			final byte[] requestPayload = identicalCommand.get().getRequestPayload();
			// Check if the identical command request payload is the same as the new request payload.
			if (Arrays.equals(messageBytes, requestPayload)) {
				LOGGER.debug("LVCC share previously created. [contextId: {}]", contextId);
				sendResponse(correlationId, requestPayload, true);
			} else {
				final String errorMessage = String.format("LVCC share previously created but for different request payload. [contextId: %s]",
						contextId);
				LOGGER.error(errorMessage);
				throw new AmqpRejectAndDontRequeueException(errorMessage);
			}
			return;
		}
		commandService.saveRequest(commandId, messageBytes);

		// Compute the Long Vote Cast Return Code shares.
		final LongReturnCodesSharePayload responsePayload = generateLongVoteCastReturnCodesSharePayload(confirmationKeyPayload.getConfirmationKey(),
				confirmationKeyPayload.getRequestId());

		// Create and send response message.
		final byte[] payloadBytes = mapper.writeValueAsBytes(responsePayload);

		commandService.saveResponse(commandId, payloadBytes);
		sendResponse(correlationId, payloadBytes, false);
		LOGGER.debug("Create LVCC shares response sent. [contextIds: {}]", contextIds);
	}

	/**
	 * Needed by Spring.
	 */
	public String getRequestQueue() {
		return requestQueue;
	}

	private void verifyPayloadSignature(final ConfirmationKeyPayload confirmationKeyPayload) {
		// Currently, we do not have a signing key in the vote-verification.
		final CryptoPrimitivesPayloadSignature signature = confirmationKeyPayload.getSignature();
		if (signature == null) {
			final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().getContextIds();
			throw new InvalidPayloadSignatureException(ConfirmationKeyPayload.class, String.format("[contextIds: %s]", contextIds));
		}
	}

	private void verifyPayloadConsistency(final ConfirmationKeyPayload confirmationKeyPayload) throws KeyManagementException {
		final ContextIds contextIds = confirmationKeyPayload.getConfirmationKey().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final ElGamalEncryptionParameters encryptionParameters = keysManager.getEncryptionParameters(electionEventId, verificationCardSetId);
		final GqGroup ccGqGroup = new GqGroup(encryptionParameters.getP(), encryptionParameters.getQ(), encryptionParameters.getG());

		if (!ccGqGroup.equals(confirmationKeyPayload.getEncryptionGroup())) {
			throw new IllegalStateException(String.format(
					"The confirmation key payload's group is different from the control-component's group. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId));
		}
	}

	private LongReturnCodesSharePayload generateLongVoteCastReturnCodesSharePayload(final ConfirmationKey confirmationKey, final String requestId)
			throws KeyManagementException, PayloadSignatureException {

		final ContextIds contextIds = confirmationKey.getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final GqGroup gqGroup = confirmationKey.getElement().getGroup();

		// Compute the LVCC shares.
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = lvccShareService.computeLVCCShares(confirmationKey, requestId);

		final LongReturnCodesSharePayload responsePayload = new LongReturnCodesSharePayload(gqGroup, longVoteCastReturnCodesShare);

		final byte[] payloadHash = hashService.recursiveHash(responsePayload);
		final PrivateKey signingKey = electionSigningKeysService.getElectionSigningPrivateKey(electionEventId);
		final X509Certificate[] certificateChain = electionSigningKeysService.getElectionSigningCertificateChain(electionEventId);

		final CryptoPrimitivesPayloadSignature payloadSignature = payloadSignatureService.sign(payloadHash, signingKey, certificateChain);
		responsePayload.setSignature(payloadSignature);
		LOGGER.info("Successfully signed response payload. [contextIds: {}]", contextIds);

		return responsePayload;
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
