/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.voting.confirmvote;

import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.security.SignatureException;
import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.votingserver.orchestrator.voting.BroadcastCommand;
import ch.post.it.evoting.votingserver.orchestrator.voting.BroadcastCommandProducer;

@Service
public class LongVoteCastReturnCodesSharesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesSharesService.class);

	private final Hash hash;
	private final ObjectMapper objectMapper;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final BroadcastCommandProducer broadcastProducerService;

	public LongVoteCastReturnCodesSharesService(
			final Hash hash,
			final ObjectMapper objectMapper,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final BroadcastCommandProducer broadcastProducerService) {
		this.hash = hash;
		this.objectMapper = objectMapper;
		this.signatureKeystoreService = signatureKeystoreService;
		this.broadcastProducerService = broadcastProducerService;
	}

	public List<ControlComponentlVCCSharePayload> getLongVoteCastReturnCodesContributions(final ContextIds contextIds,
			final GqElement confirmationKey) {
		checkNotNull(contextIds);
		checkNotNull(confirmationKey);
		LOGGER.info("Received request to compute LVCC share [contextIds: {}]", contextIds);

		// Create the contextId.
		final BigInteger confirmationKeyValue = confirmationKey.getValue();
		final String confirmationKeyAsString = Base64.getEncoder().encodeToString(hash.recursiveHash(HashableBigInteger.from(confirmationKeyValue)));
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final String contextId = String.join("-", electionEventId, verificationCardSetId, verificationCardId, confirmationKeyAsString);

		// Create VotingServerConfirmPayload to send.
		final VotingServerConfirmPayload votingServerConfirmPayload = createVotingServerConfirmPayload(contextIds, confirmationKey);

		final BroadcastCommand<ControlComponenthlVCCPayload> createLVCCCommand = new BroadcastCommand.Builder<ControlComponenthlVCCPayload>()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH)
				.payload(votingServerConfirmPayload)
				.pattern(CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN)
				.deserialization(this::deserializeHashPayload)
				.build();

		final List<ControlComponenthlVCCPayload> longReturnCodesShareHashPayloads = broadcastProducerService.sendMessagesAwaitingNotification(
				createLVCCCommand);

		LOGGER.info("Received Long Vote Cast Return Codes Share hashes [electionEventId : {}, verificationCardSetId : {}, verificationCardId : {}]",
				electionEventId, verificationCardSetId, verificationCardId);

		final BroadcastCommand<ControlComponentlVCCSharePayload> verifyLVCCCommand = new BroadcastCommand.Builder<ControlComponentlVCCSharePayload>()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH)
				.payload(longReturnCodesShareHashPayloads)
				.pattern(VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN)
				.deserialization(this::deserializeControlComponentlVCCSharePayload)
				.build();

		return broadcastProducerService.sendMessagesAwaitingNotification(verifyLVCCCommand);
	}

	private VotingServerConfirmPayload createVotingServerConfirmPayload(final ContextIds contextIds, final GqElement confirmationKeyElement) {
		final GqGroup encryptionGroup = confirmationKeyElement.getGroup();
		final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, confirmationKeyElement);

		// Create and sign payload.
		final VotingServerConfirmPayload votingServerConfirmPayload = new VotingServerConfirmPayload(encryptionGroup, confirmationKey);
		final CryptoPrimitivesSignature signature = getPayloadSignature(votingServerConfirmPayload, contextIds);
		votingServerConfirmPayload.setSignature(signature);
		LOGGER.info("Successfully signed the voting server confirm payload. [contextIds: {}]", contextIds);

		return votingServerConfirmPayload;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final VotingServerConfirmPayload votingServerConfirmPayload, final ContextIds contextIds) {
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();

		final Hashable additionalContextData = ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId,
				verificationCardId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(votingServerConfirmPayload, additionalContextData);

			return new CryptoPrimitivesSignature(signature);

		} catch (final SignatureException se) {
			final String message = String.format("Failed to sign the voting server confirm payload. [contextIds: %s]", contextIds);
			throw new IllegalStateException(message, se);
		}
	}

	private ControlComponenthlVCCPayload deserializeHashPayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, ControlComponenthlVCCPayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private ControlComponentlVCCSharePayload deserializeControlComponentlVCCSharePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, ControlComponentlVCCSharePayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

}
