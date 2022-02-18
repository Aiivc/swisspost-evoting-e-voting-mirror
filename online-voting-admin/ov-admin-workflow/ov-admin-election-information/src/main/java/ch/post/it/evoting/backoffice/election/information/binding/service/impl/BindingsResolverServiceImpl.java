/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestsBallotsRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;

/**
 * The Class BindingsResolverServiceImpl.
 */
@Service
public class BindingsResolverServiceImpl implements BindingsResolverService {

	/**
	 * The ballot box repository.
	 */
	@Autowired
	private BallotBoxRepository ballotBoxRepository;

	/**
	 * The electoral authority repository.
	 */
	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepository;

	/**
	 * The administration authority repository.
	 */
	@Autowired
	private AdministrationAuthorityRepository administrationAuthorityRepository;

	/**
	 * The ballot repository.
	 */
	@Autowired
	private BallotRepository ballotRepository;

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * The contests ballots repository.
	 */
	@Autowired
	private ContestsBallotsRepository contestsBallotsRepository;

	/**
	 * The voting card set repository.
	 */
	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	/**
	 * Checks for the election event bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	@Override
	public boolean hasTheElectionEventBindings(final String id) {

		return isElectionEventRelatedToBallots(id) || isElectionEventRelatedToBallotBoxes(id) || isElectionEventRelatedToVotingCardSets(id)
				|| isElectionEventRelatedToContests(id) || isElectionEventRelatedToElectoralAuthorities(id);
	}

	/**
	 * Checks for the ballot bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	@Override
	public boolean hasTheBallotBindings(final String id) {

		return isBallotRelatedToBallotBoxes(id) || isBallotRelatedToContests(id);
	}

	/**
	 * Checks for the ballot box bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	@Override
	public boolean hasTheBallotBoxBindings(final String id) {

		return isBallotBoxRelatedToVotingCardSets(id);
	}

	/**
	 * Checks for the contest bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	@Override
	public boolean hasTheContestBindings(final String id) {

		return isContestRelatedToBallots(id);
	}

	/**
	 * Checks for the electoral authority bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	@Override
	public boolean hasTheElectoralAuthorityBindings(final String id) {

		return isElectoralAuthorityRelatedToBallotBoxes(id);
	}

	/**
	 * Checks for the administration authority bindings.
	 *
	 * @param id the id
	 * @return true, if successful
	 */
	@Override
	public boolean hasTheAdministrationAuthorityBindings(final String id) {

		return isAdministrationAuthorityRelatedToElectionEvents(id);
	}

	/**
	 * Checks if is election event related to ballots.
	 *
	 * @param id the id
	 * @return true, if is election event related to ballots
	 */
	private boolean isElectionEventRelatedToBallots(final String id) {

		boolean isRelated = false;

		final Long numOfballots = ballotRepository.countByElectionEvent(buildTempElectionEvent(id));

		if (numOfballots != null && numOfballots.longValue() > 0L) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is election event related to ballot boxes.
	 *
	 * @param id the id
	 * @return true, if is election event related to ballot boxes
	 */
	private boolean isElectionEventRelatedToBallotBoxes(final String id) {

		boolean isRelated = false;

		final Long numOfballotBoxes = ballotBoxRepository.countByElectionEvent(buildTempElectionEvent(id));

		if (numOfballotBoxes != null && numOfballotBoxes.longValue() > 0L) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is election event related to voting card sets.
	 *
	 * @param id the id
	 * @return true, if is election event related to voting card sets
	 */
	private boolean isElectionEventRelatedToVotingCardSets(final String id) {

		boolean isRelated = false;

		final Long numOfballotVotingCardSets = votingCardSetRepository.countByElectionEvent(buildTempElectionEvent(id));

		if (numOfballotVotingCardSets != null && numOfballotVotingCardSets.longValue() > 0L) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is election event related to contests.
	 *
	 * @param id the id
	 * @return true, if is election event related to contests
	 */
	private boolean isElectionEventRelatedToContests(final String id) {

		boolean isRelated = false;

		final Long numOfContests = contestRepository.countByElectionEvent(buildTempElectionEvent(id));

		if (numOfContests != null && numOfContests.longValue() > 0L) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is election event related to electoral authorities.
	 *
	 * @param id the id
	 * @return true, if is election event related to electoral authorities
	 */
	private boolean isElectionEventRelatedToElectoralAuthorities(final String id) {

		boolean isRelated = false;

		final Long numOfElectoralAuthorities = electoralAuthorityRepository.countByElectionEvent(buildTempElectionEvent(id));

		if (numOfElectoralAuthorities != null && numOfElectoralAuthorities.longValue() > 0L) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Builds the temp election event.
	 *
	 * @param id the id
	 * @return the election event
	 */
	private ElectionEvent buildTempElectionEvent(final String id) {
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(id);
		return electionEvent;
	}

	/**
	 * Checks if is ballot related to ballot boxes.
	 *
	 * @param id the id
	 * @return true, if is ballot related to ballot boxes
	 */
	private boolean isBallotRelatedToBallotBoxes(final String id) {

		boolean isRelated = false;
		final Ballot ballot = ballotRepository.findOne(id);

		if (ballot != null && !ballot.getBallotBoxes().isEmpty()) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is ballot related to contests.
	 *
	 * @param id the id
	 * @return true, if is ballot related to contests
	 */
	private boolean isBallotRelatedToContests(final String id) {

		boolean isRelated = false;
		final Ballot ballot = ballotRepository.findOne(id);

		if (contestsBallotsRepository.countByPrimaryKeyBallot(ballot) > 0) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is ballot box related to voting card sets.
	 *
	 * @param id the id
	 * @return true, if is ballot box related to voting card sets
	 */
	private boolean isBallotBoxRelatedToVotingCardSets(final String id) {

		boolean isRelated = false;
		final BallotBox ballotBox = ballotBoxRepository.findOne(id);

		if (ballotBox != null && !ballotBox.getVotingCardSets().isEmpty()) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is contest related to ballots.
	 *
	 * @param id the id
	 * @return true, if is contest related to ballots
	 */
	private boolean isContestRelatedToBallots(final String id) {

		boolean isRelated = false;
		final Contest contest = contestRepository.findOne(id);

		if (contestsBallotsRepository.countByPrimaryKeyContest(contest) > 0) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is electoral authority related to ballot boxes.
	 *
	 * @param id the id
	 * @return true, if is electoral authority related to ballot boxes
	 */
	private boolean isElectoralAuthorityRelatedToBallotBoxes(final String id) {

		boolean isRelated = false;
		final ElectoralAuthority electoralAuthority = electoralAuthorityRepository.findOne(id);

		if (electoralAuthority != null && !electoralAuthority.getBallotBoxes().isEmpty()) {
			isRelated = true;
		}

		return isRelated;
	}

	/**
	 * Checks if is administration authority related to election events.
	 *
	 * @param id the id
	 * @return true, if is administration authority related to election events
	 */
	private boolean isAdministrationAuthorityRelatedToElectionEvents(final String id) {

		boolean isRelated = false;
		final AdministrationAuthority administrationAuthority = administrationAuthorityRepository.findOne(id);

		if (administrationAuthority != null && !administrationAuthority.getElectionEvents().isEmpty()) {
			isRelated = true;
		}

		return isRelated;
	}

}
