/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.securedatamanager.shared.repository.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;

/**
 * Service to operate with ballot boxes.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class EntityHelperService {

	private final BallotConfigService ballotConfigService;
	private final BallotBoxRepository ballotBoxRepository;
	private final VotingCardSetRepository votingCardSetRepository;

	public EntityHelperService(
			final BallotConfigService ballotConfigService,
			final BallotBoxRepository ballotBoxRepository,
			final VotingCardSetRepository votingCardSetRepository) {
		this.ballotConfigService = ballotConfigService;
		this.ballotBoxRepository = ballotBoxRepository;
		this.votingCardSetRepository = votingCardSetRepository;
	}

	public Ballot getBallotFromVotingCardSet(final String electionEventId, final String votingCardSetId) {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		final String ballotBoxId = votingCardSetRepository.getBallotBoxId(votingCardSetId);
		final String ballotId = ballotBoxRepository.getBallotId(ballotBoxId);
		return ballotConfigService.getBallot(electionEventId, ballotId);
	}

}
