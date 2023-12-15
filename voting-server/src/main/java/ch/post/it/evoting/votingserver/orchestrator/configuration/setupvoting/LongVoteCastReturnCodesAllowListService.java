/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.domain.ContextIdExtractor;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListResponsePayload;
import ch.post.it.evoting.domain.configuration.setupvoting.SetupComponentLVCCAllowListPayload;
import ch.post.it.evoting.votingserver.orchestrator.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.orchestrator.messaging.ResponseCompletionService;
import ch.post.it.evoting.votingserver.orchestrator.messaging.Serializer;

@Service
public class LongVoteCastReturnCodesAllowListService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListService.class);
	private final Serializer serializer;
	private final MessageHandler messageHandler;

	private final ResponseCompletionService responseCompletionService;

	public LongVoteCastReturnCodesAllowListService(final Serializer serializer, MessageHandler messageHandler,
			ResponseCompletionService responseCompletionService) {
		this.serializer = serializer;
		this.messageHandler = messageHandler;
		this.responseCompletionService = responseCompletionService;
	}

	public String onRequest(final String electionEventId,
			final String verificationCardSetId,
			final SetupComponentLVCCAllowListPayload setupComponentLVCCAllowListPayload) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkNotNull(setupComponentLVCCAllowListPayload);
		checkArgument(electionEventId.equals(setupComponentLVCCAllowListPayload.getElectionEventId()), "Election event id mismatch.");
		checkArgument(verificationCardSetId.equals(setupComponentLVCCAllowListPayload.getVerificationCardSetId()),
				"Verification card set id mismatch.");

		final String contextId = ContextIdExtractor.extract(setupComponentLVCCAllowListPayload);

		final String correlationId = messageHandler.sendMessage(setupComponentLVCCAllowListPayload);

		LOGGER.info("Sent the long vote cast return codes allow list for upload. [contextId: {}, correlationId: {}]", contextId, correlationId);

		return correlationId;
	}

	public void waitForResponse(final String correlationId) {
		checkNotNull(correlationId);
		responseCompletionService.registerForCompletion(correlationId).get();
	}

	@Transactional
	public void onResponse(final String correlationId,
			final LongVoteCastReturnCodesAllowListResponsePayload lastLongVoteCastReturnCodesAllowListResponsePayload) {
		checkNotNull(correlationId);
		checkNotNull(lastLongVoteCastReturnCodesAllowListResponsePayload);

		final String contextId = ContextIdExtractor.extract(lastLongVoteCastReturnCodesAllowListResponsePayload);

		LOGGER.info("Successfully uploaded long vote cast return codes allow list. [contextId: {}, correlationId: {}]", contextId, correlationId);

		responseCompletionService.notifyCompleted(correlationId);
	}

	public MessageHandler.ResponseMessageData extractMessageData(
			final LongVoteCastReturnCodesAllowListResponsePayload longVoteCastReturnCodesAllowListResponsePayload) {
		checkNotNull(longVoteCastReturnCodesAllowListResponsePayload);

		return new MessageHandler.ResponseMessageData(longVoteCastReturnCodesAllowListResponsePayload.electionEventId(),
				longVoteCastReturnCodesAllowListResponsePayload.nodeId(),
				ContextIdExtractor.extract(longVoteCastReturnCodesAllowListResponsePayload));
	}

	public LongVoteCastReturnCodesAllowListResponsePayload deserializePayload(final byte[] messageBytes) {
		checkNotNull(messageBytes);
		final byte[] messageBytesCopy = Arrays.copyOf(messageBytes, messageBytes.length);

		return serializer.deserialize(messageBytesCopy, LongVoteCastReturnCodesAllowListResponsePayload.class);
	}
}
