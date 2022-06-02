/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static ch.post.it.evoting.controlcomponents.Constants.NODE_IDS;
import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.VERIFY_LVCC_SHARE_HASH_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.utils.Validations;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShareHashPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesSharePayload;

@Service
public class LongVoteCastReturnCodesShareVerifyProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesShareVerifyProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor;
	private final VerifyLVCCHashAlgorithm verifyLVCCHashAlgorithm;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;
	private final ElectionEventService electionEventService;
	private final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	LongVoteCastReturnCodesShareVerifyProcessor(
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final VerifyLVCCHashAlgorithm verifyLVCCHashAlgorithm,
			final ExactlyOnceCommandExecutor exactlyOnceCommandExecutor,
			final SignatureKeystoreService<Alias> signatureKeystoreService,
			final ElectionEventService electionEventService,
			final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService) {
		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.exactlyOnceCommandExecutor = exactlyOnceCommandExecutor;
		this.verifyLVCCHashAlgorithm = verifyLVCCHashAlgorithm;
		this.signatureKeystoreService = signatureKeystoreService;
		this.electionEventService = electionEventService;
		this.longVoteCastReturnCodesShareService = longVoteCastReturnCodesShareService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", VERIFY_LVCC_SHARE_HASH_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN + "${nodeID}", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {
		checkNotNull(message);
		checkNotNull(message.getMessageProperties());

		final String correlationId = checkNotNull(message.getMessageProperties().getCorrelationId());
		final byte[] messageBytes = checkNotNull(message.getBody());

		final List<LongVoteCastReturnCodesShareHashPayload> longVoteCastReturnCodesShareHashPayloads =
				List.of(objectMapper.readValue(messageBytes, LongVoteCastReturnCodesShareHashPayload[].class));

		verifyPayloadsSignatures(longVoteCastReturnCodesShareHashPayloads);
		verifyPayloadsConsistency(longVoteCastReturnCodesShareHashPayloads);

		final ContextIds contextIds = longVoteCastReturnCodesShareHashPayloads.get(0).getContextIds();
		final String contextId = String.join("-",
				List.of(contextIds.electionEventId(), contextIds.verificationCardSetId(), contextIds.verificationCardId()));

		LOGGER.info("Received Long Vote Cast Return Codes Share verify request. [contextId: {}, correlationId: {}]", contextId, correlationId);

		final ExactlyOnceCommand exactlyOnceCommand = new ExactlyOnceCommand.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH.toString())
				.setTask(() -> generateLongVoteCastReturnCodesSharePayload(longVoteCastReturnCodesShareHashPayloads))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceCommandExecutor.process(exactlyOnceCommand);

		LOGGER.debug("Long Vote Cast Return Codes Share verify task successfully processed. [contextId: {}, correlationId: {}]", contextId,
				correlationId);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);

		LOGGER.info("Long Vote Cast Return Codes Share verify response sent. [contextIds: {}, correlationId: {}]", contextIds, correlationId);
	}

	private void verifyPayloadsSignatures(final List<LongVoteCastReturnCodesShareHashPayload> longVoteCastReturnCodesShareHashPayloads) {

		for (final LongVoteCastReturnCodesShareHashPayload longVoteCastReturnCodesShareHashPayload : longVoteCastReturnCodesShareHashPayloads) {

			final CryptoPrimitivesPayloadSignature signature = longVoteCastReturnCodesShareHashPayload.getSignature();
			final ContextIds contextIds = longVoteCastReturnCodesShareHashPayload.getContextIds();
			final Integer payloadNodeId = longVoteCastReturnCodesShareHashPayload.getNodeId();

			checkState(signature != null, "The signature of Long Vote Cast Return Codes Share hash payload is null. [contextIds: %s]",
					contextIds);

			final Hashable additionalContextData = ChannelSecurityContextData.hlvcc(payloadNodeId, contextIds.electionEventId(),
					contextIds.verificationCardSetId(), contextIds.verificationCardId());
			try {
				final boolean isSignatureValid = signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(payloadNodeId),
						longVoteCastReturnCodesShareHashPayload, additionalContextData, signature.getSignatureContents());

				if (!isSignatureValid) {
					throw new InvalidPayloadSignatureException(LongVoteCastReturnCodesAllowListPayload.class, String.format(
							"The signature of Long Vote Cast Return Codes Share hash payload is invalid. [contextIds: %s, payload nodeId: %s]",
							contextIds, payloadNodeId));
				}
			} catch (SignatureException e) {
				throw new IllegalStateException(String.format(
						"Cannot verify the signature of Long Vote Cast Return Codes Share hash payload. [contextIds: %s, payload nodeId: %s]",
						contextIds, payloadNodeId), e);
			}
		}
	}

	private void verifyPayloadsConsistency(final List<LongVoteCastReturnCodesShareHashPayload> longVoteCastReturnCodesShareHashPayloads) {
		final ContextIds contextIds = longVoteCastReturnCodesShareHashPayloads.get(0).getContextIds();

		final List<Integer> payloadNodeIds = longVoteCastReturnCodesShareHashPayloads.stream()
				.map(LongVoteCastReturnCodesShareHashPayload::getNodeId)
				.toList();
		checkArgument(payloadNodeIds.size() == NODE_IDS.size(),
				"There are not exactly the expected number of Long Vote Cast Return Codes Share hash payloads. [received: %s, expected: %s, contextIds: %]",
				payloadNodeIds.size(), NODE_IDS.size(), contextIds);

		final Set<Integer> payloadsNodeIdsSet = new HashSet<>(payloadNodeIds);
		checkArgument(payloadsNodeIdsSet.equals(NODE_IDS),
				"The Long Vote Cast Return Codes Share hash payloads node ids do not match the expected node ids. [received: %s, expected: %s, contextIds: %]",
				payloadsNodeIdsSet, NODE_IDS, contextIds);

		checkArgument(Validations.allEqual(longVoteCastReturnCodesShareHashPayloads.stream(), LongVoteCastReturnCodesShareHashPayload::getContextIds),
				"The Long Vote Cast Return Codes Share hash payloads do not contain all the same context ids. [contextIds: %]", contextIds);

		checkArgument(Validations.allEqual(longVoteCastReturnCodesShareHashPayloads.stream(), LongVoteCastReturnCodesShareHashPayload::getRequestId),
				"The Long Vote Cast Return Codes Share hash payloads do not contain all the same request id. [contextIds: %]", contextIds);
	}

	private byte[] generateLongVoteCastReturnCodesSharePayload(
			final List<LongVoteCastReturnCodesShareHashPayload> longVoteCastReturnCodesShareHashPayloads) {

		final VerifyLVCCHashInput verifyLVCCHashInput = buildVerifyLVCCHashInput(longVoteCastReturnCodesShareHashPayloads);

		final String hashedLongVoteCastReturnCode = verifyLVCCHashInput.hashedLongVoteCastReturnCode();
		final List<String> otherCCRsHashedLongVoteCastReturnCodes = verifyLVCCHashInput.otherCCRsHashedLongVoteCastReturnCodes();

		final LongVoteCastReturnCodesShareHashPayload longVoteCastReturnCodesShareHashPayload = longVoteCastReturnCodesShareHashPayloads.get(0);
		final ContextIds contextIds = longVoteCastReturnCodesShareHashPayload.getContextIds();
		final String requestId = longVoteCastReturnCodesShareHashPayload.getRequestId();
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardId = contextIds.verificationCardId();
		final String verificationCardSetId = contextIds.verificationCardSetId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		final boolean isVerified = verifyLVCCHashAlgorithm.verifyLVCCHash(
				hashedLongVoteCastReturnCode,
				otherCCRsHashedLongVoteCastReturnCodes,
				verificationCardId,
				new ReturnCodesNodeContext(nodeId, electionEventId, verificationCardSetId, encryptionGroup));

		checkState(isVerified, "VerifyLVCCHash algorithm returned false. [contextIds: %s]", contextIds);

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = longVoteCastReturnCodesShareService.load(contextIds, nodeId);

		final LongVoteCastReturnCodesSharePayload longVoteCastReturnCodesSharePayload =
				signPayload(new LongVoteCastReturnCodesSharePayload(encryptionGroup, longVoteCastReturnCodesShare, requestId));

		return serializePayload(longVoteCastReturnCodesSharePayload);
	}

	private VerifyLVCCHashInput buildVerifyLVCCHashInput(
			final List<LongVoteCastReturnCodesShareHashPayload> longVoteCastReturnCodesShareHashPayloads) {

		final ContextIds contextIds = longVoteCastReturnCodesShareHashPayloads.get(0).getContextIds();

		final LongVoteCastReturnCodesShareHashPayload longVoteCastReturnCodesShareHashPayload = longVoteCastReturnCodesShareHashPayloads.stream()
				.filter(payload -> payload.getNodeId() == nodeId)
				.findAny()
				.orElseThrow(() -> new IllegalStateException(
						String.format(
								"Missing Long Vote Cast Return Codes Share hash payload node contribution. [contextIds: %s, missing node id: %s]",
								contextIds, nodeId)));

		final List<LongVoteCastReturnCodesShareHashPayload> otherCCRsLongVoteCastReturnCodesShareHashPayloads = longVoteCastReturnCodesShareHashPayloads.stream()
				.filter(payload -> payload.getNodeId() != nodeId)
				.sorted(Comparator.comparingInt(LongVoteCastReturnCodesShareHashPayload::getNodeId))
				.toList();

		return new VerifyLVCCHashInput(
				longVoteCastReturnCodesShareHashPayload.getHashLongVoteCastCodeShare(),
				otherCCRsLongVoteCastReturnCodesShareHashPayloads.stream()
						.map(LongVoteCastReturnCodesShareHashPayload::getHashLongVoteCastCodeShare)
						.toList());
	}

	private LongVoteCastReturnCodesSharePayload signPayload(final LongVoteCastReturnCodesSharePayload longVoteCastReturnCodesSharePayload) {

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = longVoteCastReturnCodesSharePayload.getLongVoteCastReturnCodesShare();

		final String electionEventId = longVoteCastReturnCodesShare.electionEventId();
		final String verificationCardId = longVoteCastReturnCodesShare.verificationCardId();
		final String verificationCardSetId = longVoteCastReturnCodesShare.verificationCardSetId();
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(longVoteCastReturnCodesSharePayload,
					ChannelSecurityContextData.lvccShare(nodeId, electionEventId, verificationCardSetId, verificationCardId));
			longVoteCastReturnCodesSharePayload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

			LOGGER.info("Successfully signed Long Vote Cast Return Codes Share payload. [contextIds: {}]", contextIds);

		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not sign Long Vote Cast Return Codes Share payload. [contextIds: %s]", contextIds));
		}

		return longVoteCastReturnCodesSharePayload;
	}

	private byte[] serializePayload(final LongVoteCastReturnCodesSharePayload longVoteCastReturnCodesSharePayload) {

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = longVoteCastReturnCodesSharePayload.getLongVoteCastReturnCodesShare();

		final String electionEventId = longVoteCastReturnCodesShare.electionEventId();
		final String verificationCardId = longVoteCastReturnCodesShare.verificationCardId();
		final String verificationCardSetId = longVoteCastReturnCodesShare.verificationCardSetId();
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		try {
			final byte[] serializedPayload = objectMapper.writeValueAsBytes(longVoteCastReturnCodesSharePayload);

			LOGGER.debug("Successfully serialized Long Vote Cast Return Codes Share payload. [contextIds: {}]", contextIds);

			return serializedPayload;
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Could not serialize Long Vote Cast Return Codes Share payload. [contextIds: %s]", contextIds), e);
		}
	}

	private record VerifyLVCCHashInput(
			String hashedLongVoteCastReturnCode,
			List<String> otherCCRsHashedLongVoteCastReturnCodes) {
	}

}
