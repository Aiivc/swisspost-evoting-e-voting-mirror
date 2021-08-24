/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.ContestsBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.commons.util.SortingUtils;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestsBallotsRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class BallotsContestsBindingServiceImpl.
 */
@Service
public class BallotsAndContestsBindingServiceImpl implements BallotsAndContestsBindingService {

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
	 * The election event repository.
	 */
	@Autowired
	private ElectionEventRepository electionEventRepository;

	/**
	 * Gets the not bound ballots for contest.
	 *
	 * @param electionEventId   the election event id
	 * @param excludedBallotIds the excluded ballot ids
	 * @param pageNumber        the page number
	 * @param pageSize          the page size
	 * @param orderFieldNames   the order field names
	 * @param orderDirections   the order directions
	 * @return the not bound ballots for contest
	 */
	@Override
	public BallotPage getNotBoundBallotsForContest(final String electionEventId, final List<String> excludedBallotIds, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Getting not bound to a specific contest ballots for election event.");

		BallotPage emptyBallotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");

		Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sorting);

		Page<Ballot> page = null;
		BallotPage ballotPage = null;

		try {
			if (excludedBallotIds == null || excludedBallotIds.isEmpty()) {
				page = ballotRepository.findUnlockedBallots(electionEventId, pageRequest);
			} else {
				page = ballotRepository.findUnlockedNotBoundToContestBallots(electionEventId, excludedBallotIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Got not bound to a specific contest ballots for election event.");
			ballotPage = buildBallotPage(page, electionEventId, null);

		} catch (PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the not bound ballots for contest.");
			return emptyBallotPage;
		}

		return ballotPage;
	}

	/**
	 * Gets the not bound contests for ballot.
	 *
	 * @param electionEventId    the election event id
	 * @param excludedContestIds the excluded contest ids
	 * @param pageNumber         the page number
	 * @param pageSize           the page size
	 * @param orderFieldNames    the order field names
	 * @param orderDirections    the order directions
	 * @return the not bound contests for ballot
	 */
	@Override
	public ContestPage getNotBoundContestsForBallot(final String electionEventId, final List<String> excludedContestIds, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections) {

		LogUtil.debug(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Getting not bound to a specific ballot contests for election event.");

		ContestPage emptyContestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");

		ContestPage contestPage = null;

		Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sorting);

		Page<Contest> page = null;

		try {
			if (excludedContestIds == null || excludedContestIds.isEmpty()) {

				ElectionEvent electionEvent = electionEventRepository.findOne(electionEventId);
				if (electionEvent != null) {
					page = contestRepository.findByElectionEvent(electionEvent, pageRequest);
				}
			} else {
				page = contestRepository.findNotBoundToBallotContests(electionEventId, excludedContestIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Got not bound to a specific ballot contests for election event.");
			contestPage = buildContestPage(page, electionEventId, null);

		} catch (PropertyReferenceException pre) {
			LogUtil.error(pre, "Error trying to get the not bound contests for ballot.");
			return emptyContestPage;
		}

		return contestPage;
	}

	/**
	 * Unbind all contests from ballot.
	 *
	 * @param ballotId the ballot id
	 */
	@Override
	@Transactional
	public void unbindAllContestsFromBallot(final String ballotId) {

		LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + ballotId + " Unbinding contests from ballot.");

		Ballot ballot = ballotRepository.findOne(ballotId);

		if (ballot == null) {
			throw new ContestsBallotsBindingException("Ballot id not found");
		}

		if (ballot.getContestsBallots().isEmpty()) {
			return;
		}

		contestsBallotsRepository.delete(ballot.getContestsBallots());
		ballot.getContestsBallots().clear();
		ballotRepository.saveAndFlush(ballot);

		LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + ballotId + " Unbound contests from ballot.");
	}

	/**
	 * Bind contests to ballot.
	 *
	 * @param ballotId   the ballot id
	 * @param contestIds the contest ids
	 * @return the sets the
	 */
	@Override
	@Transactional
	public Set<ContestsBallots> bindContestsToBallot(final String ballotId, final List<String> contestIds) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotId + " Binding contests to ballot.");

		Set<ContestsBallots> boundContestsBallots = new HashSet<ContestsBallots>();

		Ballot ballot = ballotRepository.findOne(ballotId);
		if (ballot == null) {
			throw new ContestsBallotsBindingException("Ballot id not found");
		}

		for (int i = 0; i < contestIds.size(); i++) {

			Contest contest = contestRepository.findOne(contestIds.get(i));

			if (contest == null) {
				throw new ContestsBallotsBindingException("Contest id not found");
			}

			ContestsBallots contestsBallots = new ContestsBallots();
			contestsBallots.getPrimaryKey().setBallot(ballot);
			contestsBallots.getPrimaryKey().setContest(contest);
			contestsBallots.setContestOrder(i);
			boundContestsBallots.add(contestsBallots);

			contestsBallotsRepository.save(contestsBallots);

			LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + ballotId + " Bound contest with id " + contestIds.get(i) + " to ballot.");
		}

		return boundContestsBallots;
	}

	/**
	 * Bind ballots to contest.
	 *
	 * @param contest   the contest
	 * @param ballotIds the ballot ids
	 */
	@Override
	@Transactional
	public void bindBallotsToContest(final Contest contest, final List<String> ballotIds) {

		LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + contest.getId() + " Binding ballots to contest.");

		Set<Ballot> databaseBoundBallots = getDatabaseBoundBallotsToContest(contest);
		Set<Ballot> frontendBoundBallots = getFrontendBoundBallots(ballotIds);

		Set<Ballot> toBeBoundBallots = new HashSet<>(frontendBoundBallots);
		toBeBoundBallots.removeAll(databaseBoundBallots);

		Set<ContestsBallots> newContestsBallots = new HashSet<>();

		for (Ballot ballot : toBeBoundBallots) {

			ContestsBallots contestsBallots = new ContestsBallots();
			contestsBallots.getPrimaryKey().setBallot(ballot);
			contestsBallots.getPrimaryKey().setContest(contest);
			contestsBallots.setContestOrder(getNumberOfBoundContestsToBallot(ballot));

			newContestsBallots.add(contestsBallots);

			contestsBallotsRepository.save(contestsBallots);

			LogUtil.debug(ActionOnResource.BIND, "OBJECT_ID=" + contest.getId() + " Bound ballot with id " + ballot.getId() + " to contest.");
		}

		contest.getContestsBallots().addAll(newContestsBallots);
	}

	/**
	 * Unbind affected ballots and reorder contests in them.
	 *
	 * @param contest   the contest
	 * @param ballotIds the ballot ids
	 */
	@Override
	@Transactional
	public void unbindAffectedBallotsAndReorderContestsInThem(final Contest contest, final List<String> ballotIds) {

		Set<ContestsBallots> cbSetOfContest = contest.getContestsBallots();

		Set<Ballot> databaseBoundBallots = getDatabaseBoundBallotsToContest(contest);
		Set<Ballot> frontendBoundBallots = getFrontendBoundBallots(ballotIds);

		databaseBoundBallots.removeAll(frontendBoundBallots);

		for (Ballot ballot : databaseBoundBallots) {

			Set<ContestsBallots> cbSetOfBallot = ballot.getContestsBallots();

			Map<Contest, Integer> contestOrderMap = new HashMap<>();

			int contestOrder = 0;
			ContestsBallots cbToBeRemoved = null;

			for (ContestsBallots cb : cbSetOfBallot) {

				Contest thisContest = cb.getPrimaryKey().getContest();

				if (thisContest.equals(contest)) {
					contestOrder = cb.getContestOrder();
					cbToBeRemoved = cb;
				} else {
					contestOrderMap.put(thisContest, cb.getContestOrder());
				}
			}

			// unbind contest from ballot
			cbSetOfBallot.remove(cbToBeRemoved);
			// unbind ballot from contest
			cbSetOfContest.remove(cbToBeRemoved);
			contestsBallotsRepository.delete(cbToBeRemoved);

			LogUtil.debug(ActionOnResource.UNBIND, "OBJECT_ID=" + contest.getId() + " Unbound ballot with id " + ballot.getId() + " from contest.");

			// reorder contests in ballot
			for (Map.Entry<Contest, Integer> entry : contestOrderMap.entrySet()) {
				int order = entry.getValue();

				if (order > contestOrder) {
					entry.setValue(order - 1);
				}
			}

			for (ContestsBallots cb : cbSetOfBallot) {
				Contest thisContest = cb.getPrimaryKey().getContest();
				cb.setContestOrder(contestOrderMap.get(thisContest));
			}
		}
	}

	/**
	 * Gets the database bound ballots to contest.
	 *
	 * @param contest the contest
	 * @return the database bound ballots
	 */
	public Set<Ballot> getDatabaseBoundBallotsToContest(final Contest contest) {

		Set<Ballot> databaseBoundBallots = new HashSet<>();
		Set<ContestsBallots> cbSet = contest.getContestsBallots();

		for (ContestsBallots cb : cbSet) {
			databaseBoundBallots.add(cb.getPrimaryKey().getBallot());
		}

		return databaseBoundBallots;
	}

	/**
	 * Gets the frontend bound ballots.
	 *
	 * @param frontendBoundBallotIds the frontend bound ballot ids
	 * @return the frontend bound ballots
	 */
	private Set<Ballot> getFrontendBoundBallots(final List<String> frontendBoundBallotIds) {

		Set<Ballot> frontendBoundBallots = new HashSet<>();

		if (frontendBoundBallotIds != null) {

			for (String ballotId : frontendBoundBallotIds) {

				Ballot ballot = ballotRepository.findOne(ballotId);

				if (ballot == null) {
					continue;
				}

				frontendBoundBallots.add(ballot);
			}
		}

		return frontendBoundBallots;
	}

	/**
	 * Gets the number of bound contests to ballot.
	 *
	 * @param ballot the ballot
	 * @return the number of bound contests to ballot
	 */
	private int getNumberOfBoundContestsToBallot(final Ballot ballot) {

		Set<ContestsBallots> contestsBallots = ballot.getContestsBallots();

		Set<Contest> contests = new HashSet<>();

		for (ContestsBallots cb : contestsBallots) {
			contests.add(cb.getPrimaryKey().getContest());
		}

		return contests.size();
	}

	/**
	 * Builds the ballot page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the ballot page
	 */
	private BallotPage buildBallotPage(final Page<Ballot> page, final String electionEventId, final String electionEventTitle) {

		BallotPage ballotPage;

		if (page == null) {
			ballotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");
		} else {
			ballotPage = new BallotPage(page.getTotalPages(), page.getTotalElements(), page.getSize(), page.getNumber(), page.getNumberOfElements(),
					page.getContent(), electionEventId, electionEventTitle);
		}

		return ballotPage;
	}

	/**
	 * Builds the contest page.
	 *
	 * @param page               the page
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 * @return the contest page
	 */
	private ContestPage buildContestPage(final Page<Contest> page, final String electionEventId, final String electionEventTitle) {

		ContestPage contestPage;

		if (page == null) {
			contestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
		} else {
			contestPage = new ContestPage(page.getSize(), page.getTotalPages(), page.getTotalElements(), page.getNumber(), page.getNumberOfElements(),
					page.getContent(), electionEventId, electionEventTitle);
		}

		return contestPage;
	}
}
