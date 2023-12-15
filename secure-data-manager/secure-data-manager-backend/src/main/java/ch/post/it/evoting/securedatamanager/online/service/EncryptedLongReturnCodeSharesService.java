/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.RetryContext;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.setupvoting.ComputingStatus;
import ch.post.it.evoting.domain.reactor.Box;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.repository.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;
import ch.post.it.evoting.securedatamanager.shared.service.WebClientFactory;

import reactor.core.publisher.Flux;

@Service
public class EncryptedLongReturnCodeSharesService {

	private static final String VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE = "The voting-portal connection is not enabled.";
	private static final Logger LOGGER = LoggerFactory.getLogger(EncryptedLongReturnCodeSharesService.class);
	private final VotingCardSetRepository votingCardSetRepository;
	private final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;
	private final RetryableRemoteCall retryableRemoteCall;
	private final boolean isVotingPortalEnabled;
	private final WebClientFactory webClientFactory;

	public EncryptedLongReturnCodeSharesService(
			final VotingCardSetRepository votingCardSetRepository,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository,
			final RetryableRemoteCall retryableRemoteCall,
			final WebClientFactory webClientFactory,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {
		this.votingCardSetRepository = votingCardSetRepository;
		this.setupComponentVerificationDataPayloadFileRepository = setupComponentVerificationDataPayloadFileRepository;
		this.retryableRemoteCall = retryableRemoteCall;
		this.webClientFactory = webClientFactory;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Send a Setup Component verification data list to the control components to generate the encrypted long Return Code Shares (encrypted long
	 * Choice Return Code shares and encrypted long Vote Cast Return Code shares).
	 */
	@Retryable(retryFor = { UncheckedIOException.class,
			IllegalStateException.class }, maxAttemptsExpression = "${compute-gen-enc-long-code-shares.retryable-calls.max-attempts}")
	public void computeGenEncLongCodeShares(final String electionEventId, final String verificationCardSetId,
			final List<SetupComponentVerificationDataPayload> setupComponentVerificationDataPayloads) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkNotNull(setupComponentVerificationDataPayloads);
		setupComponentVerificationDataPayloads.forEach(setupComponentVerificationDataPayload ->
		{
			checkNotNull(setupComponentVerificationDataPayload);
			checkArgument(setupComponentVerificationDataPayload.getElectionEventId().equals(electionEventId));
			checkArgument(setupComponentVerificationDataPayload.getVerificationCardSetId().equals(verificationCardSetId));
		});
		checkState(isVotingPortalEnabled, VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE);

		final RetryContext retryContext = RetrySynchronizationManager.getContext();
		checkState(retryContext != null, "Unavailable retry context.");
		final int retryNumber = retryContext.getRetryCount();
		if (retryNumber != 0) {
			LOGGER.warn(
					"Retrying of request for compute the encrypted long return code shares. [retryNumber: {}, electionEventId: {}, verificationCardSetId: {}]",
					retryNumber, electionEventId, verificationCardSetId);
		}

		final ResponseEntity<Void> response = webClientFactory.getWebClient(
						String.format("Compute unsuccessful. [electionEventId: %s, verificationCardSetId: %s]",
								electionEventId, verificationCardSetId))
				.put()
				.uri(uriBuilder -> uriBuilder.path(
								"api/v1/configuration/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/computegenenclongcodeshares")
						.build(electionEventId, verificationCardSetId))
				.contentType(MediaType.APPLICATION_NDJSON)
				.accept(MediaType.APPLICATION_JSON)
				.body(Flux.fromIterable(setupComponentVerificationDataPayloads), SetupComponentVerificationDataPayload.class)
				.retrieve()
				.toBodilessEntity()
				.block();

		checkState(checkNotNull(response).getStatusCode().is2xxSuccessful());
	}

	/**
	 * Check if the control components finished the generation of the encrypted long Return Code Shares and update the status of the voting card set
	 * they belong to. The SDM checks if the number of generated encrypted long Return Code Shares (number of chunks) in the voting server corresponds
	 * to the number of Setup Component verification data (number of chunks) in the SDM.
	 */
	public void updateVotingCardSetsComputationStatus(final String electionEventId) {

		validateUUID(electionEventId);
		checkState(isVotingPortalEnabled, VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE);

		final Map<String, Object> votingCardSetsParams = new HashMap<>();
		votingCardSetsParams.put(JsonConstants.STATUS, ComputingStatus.COMPUTING.name());
		votingCardSetsParams.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);

		final String votingCardSetJSON = votingCardSetRepository.list(votingCardSetsParams);
		final JsonArray votingCardSets = JsonUtils.getJsonObject(votingCardSetJSON).getJsonArray(JsonConstants.RESULT);

		for (int i = 0; i < votingCardSets.size(); i++) {
			final JsonObject votingCardSetInArray = votingCardSets.getJsonObject(i);
			final String verificationCardSetId = votingCardSetInArray.getString(JsonConstants.VERIFICATION_CARD_SET_ID);

			final int chunkCount = setupComponentVerificationDataPayloadFileRepository.getCount(electionEventId, verificationCardSetId);

			final ComputingStatus computingStatus = webClientFactory.getWebClient(
							String.format("Get status unsuccessful. [electionEventId: %s, verificationCardSetId: %s, chunkCount: %s]",
									electionEventId,
									verificationCardSetId, chunkCount))
					.get()
					.uri(uriBuilder -> uriBuilder.path(
									"api/v1/configuration/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/chunkcount/{chunkCount}/status")
							.build(electionEventId, verificationCardSetId, chunkCount))
					.accept(MediaType.APPLICATION_JSON)
					.retrieve()
					.bodyToMono(ComputingStatus.class)
					.block();

			checkNotNull(computingStatus, "Returned status is null. [electionEventId: %s, verificationCardSetId: %s, chunkCount: %s]",
					electionEventId, verificationCardSetId, chunkCount);

			final JsonObjectBuilder builder = Json.createObjectBuilder(votingCardSetInArray);
			builder.add(JsonConstants.STATUS, computingStatus.toString());

			votingCardSetRepository.update(builder.build().toString());
		}
	}

	/**
	 * Download the control components' encrypted long Choice Return codes and the encrypted long Vote Cast Return code shares.
	 */
	public List<List<ControlComponentCodeSharesPayload>> downloadGenEncLongCodeShares(final String electionEventId,
			final String verificationCardSetId, final int chunkCount) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkArgument(chunkCount > 0);

		checkState(isVotingPortalEnabled, VOTING_PORTAL_CONNECTION_NOT_ENABLED_MESSAGE);

		return retryableRemoteCall.downloadGenEncLongCodeShares(
						electionEventId, verificationCardSetId, chunkCount).stream()
				.map(chunkList -> {
					final List<ControlComponentCodeSharesPayload> result = chunkList.stream()
							.sorted(Comparator.comparingInt(ControlComponentCodeSharesPayload::getNodeId))
							.toList();

					checkState(chunkList.stream().map(ControlComponentCodeSharesPayload::getChunkId).distinct().count() == 1,
							"All node contributions must have the same chunkId");

					checkState(ControlComponentConstants.NODE_IDS.equals(result.stream()
									.parallel()
									.map(controlComponentCodeSharesPayload -> {

										checkState(controlComponentCodeSharesPayload.getElectionEventId().equals(electionEventId),
												"The controlComponentCodeSharesPayload's election event id does not correspond to the election event id of the request");

										checkState(controlComponentCodeSharesPayload.getVerificationCardSetId().equals(verificationCardSetId),
												"The controlComponentCodeSharesPayload's verification card set id does not correspond to the verification card set id of the request");

										return controlComponentCodeSharesPayload.getNodeId();
									})
									.collect(Collectors.toSet())),
							"There must be exactly the expected number of control component code shares payloads with the expected node ids.");
					return result;
				})
				.toList();
	}

	@Service
	public static class RetryableRemoteCall {
		private static final Logger LOGGER = LoggerFactory.getLogger(EncryptedLongReturnCodeSharesService.RetryableRemoteCall.class);
		private final WebClientFactory webClientFactory;

		public RetryableRemoteCall(final WebClientFactory webClientFactory) {
			this.webClientFactory = webClientFactory;
		}

		@Retryable(retryFor = { UncheckedIOException.class,
				IOException.class }, maxAttemptsExpression = "${download-genenclongcodeshares.retryable-calls.max-attempts}")
		List<List<ControlComponentCodeSharesPayload>> downloadGenEncLongCodeShares(final String electionEventId, final String verificationCardSetId,
				final int chunkCount) {
			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);
			checkArgument(chunkCount > 0);

			final RetryContext retryContext = RetrySynchronizationManager.getContext();
			checkState(retryContext != null, "Unavailable retry context.");
			final int retryNumber = retryContext.getRetryCount();
			if (retryNumber != 0) {
				LOGGER.warn(
						"Retrying of request for downloading the GenEncLongCodeShares. [retryNumber: {}, electionEventId: {}, verificationCardSetId: {}]",
						retryNumber, electionEventId, verificationCardSetId);
			}

			final List<Integer> chunkIds = IntStream.range(0, chunkCount).boxed().toList();

			return webClientFactory.getWebClient(
							String.format("Download unsuccessful. [electionEventId: %s, verificationCardSetId: %s]",
									electionEventId, verificationCardSetId))
					.post()
					.uri(uriBuilder -> uriBuilder.path(
									"api/v1/configuration/electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/download")
							.build(electionEventId, verificationCardSetId))
					.contentType(MediaType.APPLICATION_NDJSON)
					.accept(MediaType.APPLICATION_NDJSON)
					.body(Flux.fromIterable(chunkIds), Integer.class)
					.retrieve()
					.bodyToFlux(new ParameterizedTypeReference<Box<List<ControlComponentCodeSharesPayload>>>() {
					})
					.map(Box::boxed)
					.collectList()
					.block();
		}
	}
}
