/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

/**
 * Service to operate with ballot boxes.
 */
@Service
public class EntityHelper {

	private final BallotService ballotService;
	private final BallotBoxRepository ballotBoxRepository;
	private final VotingCardSetRepository votingCardSetRepository;

	public EntityHelper(
			final BallotService ballotService,
			final BallotBoxRepository ballotBoxRepository,
			final VotingCardSetRepository votingCardSetRepository) {
		this.ballotService = ballotService;
		this.ballotBoxRepository = ballotBoxRepository;
		this.votingCardSetRepository = votingCardSetRepository;
	}

	public Ballot getBallotFromVotingCardSet(final String electionEventId, final String votingCardSetId) {
		final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);
		final String ballotId = ballotBoxRepository.getBallotId(ballotBoxId);
		return ballotService.getBallot(electionEventId, ballotId);
	}

}
