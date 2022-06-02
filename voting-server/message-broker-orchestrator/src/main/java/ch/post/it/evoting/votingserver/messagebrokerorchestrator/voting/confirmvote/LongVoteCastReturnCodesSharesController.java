/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKeyPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShareHashPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesSharePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.BroadcastCommand;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.BroadcastCommandProducer;

@RestController
public class LongVoteCastReturnCodesSharesController {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesSharesController.class);

	private final ObjectMapper objectMapper;
	private final BroadcastCommandProducer broadcastProducerService;

	public LongVoteCastReturnCodesSharesController(final ObjectMapper objectMapper, final BroadcastCommandProducer broadcastProducerService) {
		this.objectMapper = objectMapper;
		this.broadcastProducerService = broadcastProducerService;
	}

	@PostMapping("/api/v1/voting/confirmvote/lvccshare/electionevent/{electionEventId}/verificationCardSetId/{verificationCardSetId}/verificationCardId/{verificationCardId}")
	public List<LongVoteCastReturnCodesSharePayload> getLongVoteCastReturnCodesContributions(
			@PathVariable
			final String electionEventId,
			@PathVariable
			final String verificationCardSetId,
			@PathVariable
			final String verificationCardId,
			@RequestBody
			final ConfirmationKeyPayload confirmationKeyPayload)
			throws ExecutionException, InterruptedException, TimeoutException {

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));

		BroadcastCommand<LongVoteCastReturnCodesSharePayload> command = new BroadcastCommand.Builder<LongVoteCastReturnCodesSharePayload>()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE)
				.payload(confirmationKeyPayload)
				.pattern(CREATE_LVCC_SHARE_REQUEST_PATTERN)
				.deserialization(this::deserializeLongVoteCastReturnCodesSharePayload)
				.build();

		return broadcastProducerService.sendMessagesAwaitingNotification(command);
	}

	private LongVoteCastReturnCodesSharePayload deserializeLongVoteCastReturnCodesSharePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, LongVoteCastReturnCodesSharePayload.class);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@PostMapping("/api/v1.1/voting/confirmvote/longvotecastreturncodeshare/electionevent/{electionEventId}/verificationCardSetId/{verificationCardSetId}/verificationCardId/{verificationCardId}")
	public List<LongVoteCastReturnCodesSharePayload> getLongVoteCastReturnCodesContributionsNew(
			@PathVariable
			final String electionEventId,
			@PathVariable
			final String verificationCardSetId,
			@PathVariable
			final String verificationCardId,
			@RequestBody
			final ConfirmationKeyPayload confirmationKeyPayload)
			throws ExecutionException, InterruptedException, TimeoutException {

		validateUUID(electionEventId);
		validateUUID(verificationCardId);
		checkNotNull(confirmationKeyPayload);
		LOGGER.info("Received request to compute LVCC share [electionEventId : {}, verificationCardSetId : {}, verificationCardId : {}]",
				electionEventId, verificationCardSetId, verificationCardId);

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));

		final BroadcastCommand<LongVoteCastReturnCodesShareHashPayload> createLVCCCommand = new BroadcastCommand.Builder<LongVoteCastReturnCodesShareHashPayload>()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH)
				.payload(confirmationKeyPayload)
				.pattern(CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN)
				.deserialization(this::deserializeHashPayload)
				.build();

		final List<LongVoteCastReturnCodesShareHashPayload> longReturnCodesShareHashPayloads =
				broadcastProducerService.sendMessagesAwaitingNotification(createLVCCCommand);

		LOGGER.info("Received Long Vote Cast Return Codes Share hashes [electionEventId : {}, verificationCardSetId : {}, verificationCardId : {}]",
				electionEventId, verificationCardSetId, verificationCardId);

		final BroadcastCommand<LongVoteCastReturnCodesSharePayload> verifyLVCCCommand = new BroadcastCommand.Builder<LongVoteCastReturnCodesSharePayload>()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH)
				.payload(longReturnCodesShareHashPayloads)
				.pattern(VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN)
				.deserialization(this::deserializeLongVoteCastReturnCodesSharePayload)
				.build();

		return broadcastProducerService.sendMessagesAwaitingNotification(verifyLVCCCommand);
	}

	private LongVoteCastReturnCodesShareHashPayload deserializeHashPayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, LongVoteCastReturnCodesShareHashPayload.class);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

}
