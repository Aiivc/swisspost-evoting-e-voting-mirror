/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;

/**
 * The Interface VotingCardDownloadProxy.
 */
public interface VotingCardDownloadProxy {

	/**
	 * Download inactive voting cards.
	 *
	 * @param electionEventId the election event id
	 * @return InputStreamResource to return to the client
	 */
	ResponseEntity<InputStreamResource> downloadInactiveVotingCards(String electionEventId);
}
