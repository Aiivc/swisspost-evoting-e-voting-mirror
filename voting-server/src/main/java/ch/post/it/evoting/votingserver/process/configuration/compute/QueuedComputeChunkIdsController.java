/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.compute;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.votingserver.process.ElectionEventStateService;

@RestController
@RequestMapping("/api/v1/configuration")
public class QueuedComputeChunkIdsController {

	private static final Logger LOGGER = LoggerFactory.getLogger(QueuedComputeChunkIdsController.class);

	private final QueuedComputeChunkIdsService queuedComputeChunkIdsService;
	private final ElectionEventStateService electionEventStateService;

	public QueuedComputeChunkIdsController(
			final QueuedComputeChunkIdsService queuedComputeChunkIdsService,
			final ElectionEventStateService electionEventStateService) {
		this.queuedComputeChunkIdsService = queuedComputeChunkIdsService;
		this.electionEventStateService = electionEventStateService;
	}

	@GetMapping(value = "electionevent/{electionEventId}/verificationcardset/{verificationCardSetId}/queuedcomputechunkids")
	public ImmutableList<Integer> getQueuedComputeChunkIds(
			@PathVariable
			final String electionEventId,
			@PathVariable
			final String verificationCardSetId) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		electionEventStateService.checkInSetupPhase(electionEventId);

		LOGGER.debug("Received request for queued compute chunk ids. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		return queuedComputeChunkIdsService.getQueuedComputeChunkIds(electionEventId, verificationCardSetId);
	}

}
