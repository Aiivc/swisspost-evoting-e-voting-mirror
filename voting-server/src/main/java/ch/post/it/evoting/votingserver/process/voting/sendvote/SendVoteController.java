/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceContext;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceService;
import ch.post.it.evoting.votingserver.idempotence.IdempotentResult;
import ch.post.it.evoting.votingserver.process.Constants;
import ch.post.it.evoting.votingserver.process.IdentifierValidationService;
import ch.post.it.evoting.votingserver.process.voting.AuthenticationChallenge;
import ch.post.it.evoting.votingserver.process.voting.AuthenticationStep;
import ch.post.it.evoting.votingserver.protocol.voting.authenticatevoter.VerifyAuthenticationChallengeService;

/**
 * Web service for retrieving the short Choice Return Codes (in collaboration with the control components).
 */
@RestController
@RequestMapping("api/v1/processor/voting/sendvote")
public class SendVoteController {

	private static final Logger LOGGER = LoggerFactory.getLogger(SendVoteController.class);

	private final SendVoteService sendVoteService;
	private final IdentifierValidationService identifierValidationService;
	private final IdempotenceService<IdempotenceContext> idempotenceService;
	private final VerifyAuthenticationChallengeService verifyAuthenticationChallengeService;

	public SendVoteController(
			final SendVoteService sendVoteService,
			final IdentifierValidationService identifierValidationService,
			final IdempotenceService<IdempotenceContext> idempotenceService,
			final VerifyAuthenticationChallengeService verifyAuthenticationChallengeService) {
		this.sendVoteService = sendVoteService;
		this.identifierValidationService = identifierValidationService;
		this.idempotenceService = idempotenceService;
		this.verifyAuthenticationChallengeService = verifyAuthenticationChallengeService;
	}

	/**
	 * Retrieves the short Choice Return Codes for a given election event id and voting card id using a vote.
	 *
	 * @param electionEventId       the election event id.
	 * @param verificationCardSetId the verification card set id.
	 * @param credentialId          the credential id
	 * @param verificationCardId    the verification card id.
	 * @param sendVotePayload       the payload containing the vote, needed ids and authentication data.
	 * @return the short Choice Return Codes.
	 */
	@PostMapping("electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/credentialId/{credentialId}/verificationcard/{verificationCardId}")
	public Mono<SendVoteResponsePayload> retrieveShortChoiceReturnCodes(
			@PathVariable(Constants.PARAMETER_VALUE_ELECTION_EVENT_ID)
			final String electionEventId,
			@PathVariable(Constants.PARAMETER_VALUE_VERIFICATION_CARD_SET_ID)
			final String verificationCardSetId,
			@PathVariable(Constants.PARAMETER_VALUE_CREDENTIAL_ID)
			final String credentialId,
			@PathVariable(Constants.PARAMETER_VALUE_VERIFICATION_CARD_ID)
			final String verificationCardId,
			@RequestBody
			final SendVotePayload sendVotePayload,
			final ServerHttpResponse response) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(credentialId);
		validateUUID(verificationCardId);
		checkNotNull(sendVotePayload);

		final ContextIds contextIds = sendVotePayload.encryptedVerifiableVote().contextIds();
		LOGGER.debug("Received request to retrieve short Choice Return Codes. [contextIds: {}, credentialId: {}]", contextIds, credentialId);

		// Cross validate ids.
		checkArgument(electionEventId.equals(contextIds.electionEventId()),
				"The request election event id does not match the payload election event id.");
		checkArgument(verificationCardSetId.equals(contextIds.verificationCardSetId()),
				"The request verification card set id does not match the payload verification card set id.");
		checkArgument(verificationCardId.equals(contextIds.verificationCardId()),
				"The request verification card id does not match the payload verification card id.");

		final AuthenticationChallenge authenticationChallenge = sendVotePayload.authenticationChallenge();
		final String payloadCredentialId = authenticationChallenge.derivedVoterIdentifier();
		checkArgument(credentialId.equals(payloadCredentialId), "The request credential id does not match the payload credential id.");

		// Validate contexts ids coherence.
		identifierValidationService.validateContextIdsAndCredentialId(contextIds, credentialId);
		LOGGER.debug("Validated context ids. [contextIds: {}, credentialId: {}", contextIds, credentialId);

		// Verify authentication challenge.
		verifyAuthenticationChallengeService.verifyAuthenticationChallenge(electionEventId, AuthenticationStep.SEND_VOTE, authenticationChallenge);

		// Prepare idempotency context.
		final String executionKey = String.format("%s-%s-%s-%s", contextIds.electionEventId(), contextIds.verificationCardSetId(),
				contextIds.verificationCardId(), credentialId);

		final Supplier<CompletableFuture<ImmutableList<String>>> execution =
				() -> sendVoteService.retrieveShortChoiceReturnCodes(contextIds, credentialId, sendVotePayload.encryptedVerifiableVote(),
						sendVotePayload.encryptedAbstentionVector());

		final Supplier<CompletableFuture<ImmutableList<String>>> getter =
				() -> sendVoteService.getShortChoiceReturnCodes(contextIds, credentialId);

		// Retrieve short Choice Return Codes.
		return Mono.just(1)
				.subscribeOn(Schedulers.boundedElastic())
				.map(_ -> {
					final IdempotentResult<CompletableFuture<ImmutableList<String>>> result =
							idempotenceService.execute(IdempotenceContext.SEND_VOTE, executionKey, sendVotePayload, execution, getter);
					final boolean bypassed = result.bypassed();

					return result.value()
							.thenApply(shortChoiceReturnCodes -> {
								LOGGER.info("Short Choice Return Codes retrieved successfully. [contextIds: {}, credentialId: {}]", contextIds,
										credentialId);
								response.getHeaders().add("X-Idempotent-Response", String.valueOf(bypassed));
								return new SendVoteResponsePayload(shortChoiceReturnCodes);
							});
				})
				.flatMap(Mono::fromFuture);
	}

}
