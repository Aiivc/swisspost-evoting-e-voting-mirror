/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.process.VerificationCardService;

@Service
public class SendVoteService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SendVoteService.class);

	private final VerificationCardService verificationCardService;
	private final ChoiceReturnCodesService choiceReturnCodesService;

	public SendVoteService(
			final VerificationCardService verificationCardService,
			final ChoiceReturnCodesService choiceReturnCodesService) {
		this.verificationCardService = verificationCardService;
		this.choiceReturnCodesService = choiceReturnCodesService;
	}

	/**
	 * Asks the control components for the short Choice Return Codes.
	 *
	 * @param contextIds                the context ids. Must be non-null.
	 * @param credentialId              the credential id. Must be a valid UUID.
	 * @param encryptedVerifiableVote   the encrypted verifiable vote. Must be non-null.
	 * @param encryptedAbstentionVector the encrypted abstention vector. Must be non-null.
	 * @return the short Choice Return Codes computed by the control components.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws FailedValidationException if {@code credentialId} is no a valid UUID.
	 */
	public CompletableFuture<ImmutableList<String>> retrieveShortChoiceReturnCodes(final ContextIds contextIds, final String credentialId,
			final EncryptedVerifiableVote encryptedVerifiableVote, final EncryptedAbstentionVector encryptedAbstentionVector) {

		checkNotNull(contextIds);
		validateUUID(credentialId);
		checkNotNull(encryptedVerifiableVote);
		checkNotNull(encryptedAbstentionVector);

		return choiceReturnCodesService.retrieveShortChoiceReturnCodes(contextIds, credentialId, encryptedVerifiableVote, encryptedAbstentionVector)
				.thenApply(choiceReturnCodes -> choiceReturnCodes);
	}

	/**
	 * Gets the short Choice Return Codes directly from the database, as it was previously computed.
	 *
	 * @param contextIds   the context ids. Must be non-null.
	 * @param credentialId the credential id. Must be a valid UUID.
	 * @return the short Choice Return Codes previously computed.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws FailedValidationException if {@code credentialId} is no a valid UUID.
	 */
	public CompletableFuture<ImmutableList<String>> getShortChoiceReturnCodes(final ContextIds contextIds, final String credentialId) {
		checkNotNull(contextIds);
		validateUUID(credentialId);

		LOGGER.warn(
				"The vote is already sent but not confirmed. Returning previously calculated short Choice Return Codes. [contextIds: {}, credentialId: {}]",
				contextIds, credentialId);
		final ImmutableList<String> shortVoteCastReturnCode = verificationCardService.getShortChoiceReturnCodes(credentialId);

		return CompletableFuture.completedFuture(shortVoteCastReturnCode);
	}

}
