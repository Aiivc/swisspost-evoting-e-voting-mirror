/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.preliminaries.agreementalgorithms;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms.GetHashExtractedElectionEventAlgorithm;

@Service
public class GetHashExtractedElectionEventService {

	private final GetHashExtractedElectionEventAlgorithm getHashExtractedElectionEventAlgorithm;
	private final ExtractElectionEventService extractElectionEventService;

	public GetHashExtractedElectionEventService(final GetHashExtractedElectionEventAlgorithm getHashExtractedElectionEventAlgorithm,
			final ExtractElectionEventService extractElectionEventService) {
		this.getHashExtractedElectionEventAlgorithm = getHashExtractedElectionEventAlgorithm;
		this.extractElectionEventService = extractElectionEventService;
	}

	@Cacheable(value = "extractedElectionEventHashes", sync = true)
	public String getHashExtractedElectionEvent(final String electionEventId) {
		validateUUID(electionEventId);

		final ExtractedElectionEvent extractedElectionEvent = extractElectionEventService.extractElectionEvent(electionEventId);

		return getHashExtractedElectionEventAlgorithm.getHashExtractedElectionEvent(extractedElectionEvent);
	}
}
