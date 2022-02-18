/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.sendvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;

import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.EncryptedVerifiableVotePayload;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;

@RestController
@RequestMapping("/api/v1/voting/sendvote")
public class ReturnCodesPartialDecryptContributionsController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesPartialDecryptContributionsController.class);

	private final ObjectMapper objectMapper;
	private final CommandService commandService;
	private final Cache<String, CompletableFuture<String>> inFlightRequests;
	private final ReturnCodesPartialDecryptContributionsProducer returnCodesPartialDecryptContributionsProducer;

	@Value("${controller.completable.future.timeout.seconds}")
	private int controllerCompletableFutureTimeout;

	@Autowired
	private EntityManager entityManager;

	public ReturnCodesPartialDecryptContributionsController(
			final ObjectMapper objectMapper,
			final CommandService commandService,
			final Cache<String, CompletableFuture<String>> inFlightRequests,
			final ReturnCodesPartialDecryptContributionsProducer returnCodesPartialDecryptContributionsProducer) {
		this.returnCodesPartialDecryptContributionsProducer = returnCodesPartialDecryptContributionsProducer;
		this.inFlightRequests = inFlightRequests;
		this.commandService = commandService;
		this.objectMapper = objectMapper;
	}

	@PostMapping("/partialdecrypt/electionevent/{electionEventId}/verificationCardSetId/{verificationCardSetId}/verificationCardId/{verificationCardId}")
	public List<PartiallyDecryptedEncryptedPCCPayload> getChoiceReturnCodesPartialDecryptContributions(
			@PathVariable
			final String electionEventId,
			@PathVariable
			final String verificationCardSetId,
			@PathVariable
			final String verificationCardId,
			@RequestBody
			final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload) throws ExecutionException, InterruptedException, TimeoutException {

		checkNotNull(electionEventId, "Election event Id should not be null");
		checkNotNull(verificationCardSetId, "Verification Card Set Id should not be null");
		checkNotNull(verificationCardId, "Verification Card Id Id should not be null");
		checkNotNull(encryptedVerifiableVotePayload, "Encrypted vote payload must not be null");
		final String correlationId = UUID.randomUUID().toString();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		LOGGER.info("Processing partial decrypt calculation. [contextId: {}, correlationId: {}]", contextId, correlationId);

		final CompletableFuture<String> completableFuture = new CompletableFuture<>();
		inFlightRequests.put(correlationId, completableFuture);

		final Context context = Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC;
		returnCodesPartialDecryptContributionsProducer.send(contextId, context, correlationId, encryptedVerifiableVotePayload);

		completableFuture.get(controllerCompletableFutureTimeout, TimeUnit.SECONDS);
		inFlightRequests.invalidate(correlationId);

		LOGGER.info("All nodes have completed their calculations. [contextId: {}, correlationId: {}]", contextId, correlationId);

		List<Command> allMessagesWithCorrelationId = commandService.findAllCommandsWithResponsePayload(correlationId);
		if (allMessagesWithCorrelationId.size() != MessageBrokerOrchestratorApplication.NODE_IDS.size()) {
			throw new IllegalStateException(String.format("The number of node response is invalid. [expected: %s, actual: %s]",
					MessageBrokerOrchestratorApplication.NODE_IDS.size(), allMessagesWithCorrelationId.size()));
		}

		if (allMessagesWithCorrelationId.stream().anyMatch(command -> command.getResponsePayload() == null)) {
			LOGGER.info("Response payloads null, clearing entity manager. [contextId: {}, correlationId: {}]", contextId, correlationId);
			entityManager.clear();
			allMessagesWithCorrelationId = commandService.findAllCommandsWithResponsePayload(correlationId);
		}

		return allMessagesWithCorrelationId.stream()
				.map(Command::getResponsePayload)
				.map(this::deserializePayload)
				.collect(Collectors.toList());
	}

	private PartiallyDecryptedEncryptedPCCPayload deserializePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, PartiallyDecryptedEncryptedPCCPayload.class);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
