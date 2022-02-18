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
import ch.post.it.evoting.domain.returncodes.CombinedPartiallyDecryptedEncryptedPCCPayload;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesSharePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;

@RestController
@RequestMapping("/api/v1/voting/sendvote")
public class ReturnCodesLCCShareContributionsController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesLCCShareContributionsController.class);

	private final ObjectMapper objectMapper;
	private final CommandService commandService;
	private final Cache<String, CompletableFuture<String>> inFlightRequests;
	private final ReturnCodesLCCShareContributionsProducer returnCodesLCCShareContributionsProducer;

	@Value("${controller.completable.future.timeout.seconds}")
	private int controllerCompletableFutureTimeout;

	@Autowired
	private EntityManager entityManager;

	public ReturnCodesLCCShareContributionsController(
			final ObjectMapper objectMapper,
			final CommandService commandService,
			final Cache<String, CompletableFuture<String>> inFlightRequests,
			final ReturnCodesLCCShareContributionsProducer returnCodesLCCShareContributionsProducer) {
		this.returnCodesLCCShareContributionsProducer = returnCodesLCCShareContributionsProducer;
		this.inFlightRequests = inFlightRequests;
		this.commandService = commandService;
		this.objectMapper = objectMapper;
	}

	@PostMapping("/lccshare/electionevent/{electionEventId}/verificationCardSetId/{verificationCardSetId}/verificationCardId/{verificationCardId}")
	public List<LongReturnCodesSharePayload> getLongChoiceReturnCodesContributions(
			@PathVariable
			final String electionEventId,
			@PathVariable
			final String verificationCardSetId,
			@PathVariable
			final String verificationCardId,
			@RequestBody
			final CombinedPartiallyDecryptedEncryptedPCCPayload combinedPartiallyDecryptedEncryptedPCCPayload)
			throws ExecutionException, InterruptedException, TimeoutException {

		checkNotNull(electionEventId, "Election event Id should not be null");
		checkNotNull(verificationCardSetId, "Verification Card Set Id should not be null");
		checkNotNull(verificationCardId, "Verification Card Id Id should not be null");
		checkNotNull(combinedPartiallyDecryptedEncryptedPCCPayload, "Encrypted vote payload must not be null");
		final String correlationId = UUID.randomUUID().toString();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		LOGGER.info("Processing LCC share calculation. [contextId: {}, correlationId: {}]", contextId, correlationId);

		final CompletableFuture<String> completableFuture = new CompletableFuture<>();
		inFlightRequests.put(correlationId, completableFuture);

		final Context context = Context.VOTING_RETURN_CODES_CREATE_LCC_SHARE;
		returnCodesLCCShareContributionsProducer.send(contextId, context, correlationId, combinedPartiallyDecryptedEncryptedPCCPayload);

		completableFuture.get(controllerCompletableFutureTimeout, TimeUnit.SECONDS);
		inFlightRequests.invalidate(correlationId);

		LOGGER.info("All nodes have completed their LCC share calculations. [contextId: {}, correlationId: {}]", contextId, correlationId);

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

	private LongReturnCodesSharePayload deserializePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, LongReturnCodesSharePayload.class);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
