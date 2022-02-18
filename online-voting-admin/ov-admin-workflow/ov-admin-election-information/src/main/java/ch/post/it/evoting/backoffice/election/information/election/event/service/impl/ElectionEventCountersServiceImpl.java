/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.counter.Countable;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;

/**
 * The Class ElectionEventCountersServiceImpl.
 */
@Service
public class ElectionEventCountersServiceImpl implements ElectionEventCountersService {

	/**
	 * The election event counters repository.
	 */
	@Autowired
	private ElectionEventCountersRepository electionEventCountersRepository;

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * Initialize.
	 *
	 * @param electionEvent the election event
	 * @return the election event counters
	 */
	@Override
	public ElectionEventCounters initialize(final ElectionEvent electionEvent) {

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);
		electionEventCounters.setId(PrimaryKeyGenerator.generate());
		electionEvent.setElectionEventCounters(electionEventCounters);
		return electionEventCounters;
	}

	/**
	 * Update count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param countable             the countable
	 */
	@Override
	public void updateCount(final ElectionEventCounters electionEventCounters, final Countable countable) {

		if (countable instanceof Contest) {
			final Contest contest = (Contest) countable;
			updateContestsCount(electionEventCounters, contest);
		}

		if (countable instanceof Ballot) {
			final Ballot ballot = (Ballot) countable;
			updateBallotsCount(electionEventCounters, ballot);
		}

		if (countable instanceof BallotBox) {
			final BallotBox ballotBox = (BallotBox) countable;
			updateBallotBoxesCount(electionEventCounters, ballotBox);
		}

		if (countable instanceof VotingCardSet) {
			final VotingCardSet votingCardSet = (VotingCardSet) countable;
			updateVotingCardSetsCount(electionEventCounters, votingCardSet);
		}

		if (countable instanceof ElectoralAuthority) {
			final ElectoralAuthority electoralAuthority = (ElectoralAuthority) countable;
			updateElectoralAuthoritiesCount(electionEventCounters, electoralAuthority);
		}
	}

	/**
	 * Update contests count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param contest               the contest
	 */
	private void updateContestsCount(final ElectionEventCounters electionEventCounters, final Contest contest) {

		final int newContestCount = contestRepository.countByElectionEvent(contest.getElectionEvent()).intValue();

		electionEventCounters.setContestsCount(newContestCount);
		electionEventCountersRepository.save(electionEventCounters);
	}

	/**
	 * Update ballots count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param ballot                the ballot
	 */
	private void updateBallotsCount(final ElectionEventCounters electionEventCounters, final Ballot ballot) {
		final int newBallotsCount = ballotRepository.countByElectionEvent(ballot.getElectionEvent()).intValue();

		electionEventCounters.setBallotsCount(newBallotsCount);
		electionEventCountersRepository.save(electionEventCounters);
	}

	/**
	 * Update ballot boxes count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param ballotBox             the ballot box
	 */
	private void updateBallotBoxesCount(final ElectionEventCounters electionEventCounters, final BallotBox ballotBox) {
		final int newBallotBoxesCount = ballotBoxRepository.countByElectionEvent(ballotBox.getElectionEvent()).intValue();

		electionEventCounters.setBallotBoxesCount(newBallotBoxesCount);
		electionEventCountersRepository.save(electionEventCounters);
	}

	/**
	 * Update voting card sets count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param votingCardSet         the voting card set
	 */
	private void updateVotingCardSetsCount(final ElectionEventCounters electionEventCounters, final VotingCardSet votingCardSet) {
		final int newVotingCardSetsCount = votingCardSetRepository.countByElectionEvent(votingCardSet.getElectionEvent()).intValue();

		electionEventCounters.setVotingCardSetsCount(newVotingCardSetsCount);
		electionEventCountersRepository.save(electionEventCounters);
	}

	/**
	 * Update electoral authorities count.
	 *
	 * @param electionEventCounters the election event counters
	 * @param electoralAuthority    the electoral authority
	 */
	private void updateElectoralAuthoritiesCount(final ElectionEventCounters electionEventCounters, final ElectoralAuthority electoralAuthority) {
		final int newVotingCardSetsCount = electoralAuthorityRepository.countByElectionEvent(electoralAuthority.getElectionEvent()).intValue();

		electionEventCounters.setElectionAuthoritiesCount(newVotingCardSetsCount);
		electionEventCountersRepository.save(electionEventCounters);
	}
}
