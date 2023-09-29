/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.voting.sendvote;

import static ch.post.it.evoting.domain.SharedQueue.PARTIAL_DECRYPT_PCC_REQUEST_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.votingserver.orchestrator.voting.BroadcastCommand;
import ch.post.it.evoting.votingserver.orchestrator.voting.BroadcastCommandProducer;

@Service
public class ReturnCodesPartialDecryptContributionsService {

	private final ObjectMapper objectMapper;
	private final BroadcastCommandProducer broadcastCommandProducer;
	private final SignatureKeystore<Alias> signatureKeystoreService;

	public ReturnCodesPartialDecryptContributionsService(
			final ObjectMapper objectMapper,
			final BroadcastCommandProducer broadcastCommandProducer,
			final SignatureKeystore<Alias> signatureKeystoreService) {
		this.objectMapper = objectMapper;
		this.broadcastCommandProducer = broadcastCommandProducer;
		this.signatureKeystoreService = signatureKeystoreService;
	}

	public List<ControlComponentPartialDecryptPayload> getChoiceReturnCodesPartialDecryptContributions(final ContextIds contextIds,
			final EncryptedVerifiableVote encryptedVerifiableVote) {
		checkNotNull(contextIds);
		checkNotNull(encryptedVerifiableVote);

		// Create the contextId.
		final String electionEventId = contextIds.electionEventId();
		final String verificationCardSetId = contextIds.verificationCardSetId();
		final String verificationCardId = contextIds.verificationCardId();
		final String contextId = String.join("-", electionEventId, verificationCardSetId, verificationCardId);

		// Create and sign VotingServerEncryptedVotePayload with secret signing key.
		final GqGroup gqGroup = encryptedVerifiableVote.encryptedVote().getGroup();
		final VotingServerEncryptedVotePayload votingServerEncryptedVotePayload = new VotingServerEncryptedVotePayload(gqGroup,
				encryptedVerifiableVote);

		final CryptoPrimitivesSignature signature = getPayloadSignature(contextIds, votingServerEncryptedVotePayload);
		votingServerEncryptedVotePayload.setSignature(signature);

		final BroadcastCommand<ControlComponentPartialDecryptPayload> broadcastCommand = new BroadcastCommand.Builder<ControlComponentPartialDecryptPayload>()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC)
				.payload(votingServerEncryptedVotePayload)
				.pattern(PARTIAL_DECRYPT_PCC_REQUEST_PATTERN)
				.deserialization(this::deserializePayload)
				.build();

		final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads = broadcastCommandProducer.sendMessagesAwaitingNotification(
				broadcastCommand);

		return controlComponentPartialDecryptPayloads.stream()
				.sorted(Comparator.comparingInt(
						controlComponentPartialDecryptPayload -> controlComponentPartialDecryptPayload.getPartiallyDecryptedEncryptedPCC().nodeId()))
				.toList();
	}

	private CryptoPrimitivesSignature getPayloadSignature(final ContextIds contextIds, final VotingServerEncryptedVotePayload payload) {
		final Hashable additionalContextData = ChannelSecurityContextData.votingServerEncryptedVote(contextIds.electionEventId(),
				contextIds.verificationCardSetId(), contextIds.verificationCardId());
		try {
			final byte[] signature = signatureKeystoreService.generateSignature(payload, additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not generate voting server encrypted vote payload signature. [contextIds: %s]", contextIds));
		}
	}

	private ControlComponentPartialDecryptPayload deserializePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, ControlComponentPartialDecryptPayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

}
