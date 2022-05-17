/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

		final BallotPage emptyBallotPage = new BallotPage(0, 0L, 0, 0, 0, new ArrayList<Ballot>(), "N/A", "N/A");

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<Ballot> page;
		BallotPage ballotPage;

		try {
			if (excludedBallotIds == null || excludedBallotIds.isEmpty()) {
				page = ballotRepository.findUnlockedBallots(electionEventId, pageRequest);
			} else {
				page = ballotRepository.findUnlockedNotBoundToContestBallots(electionEventId, excludedBallotIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Got not bound to a specific contest ballots for election event.");
			ballotPage = buildBallotPage(page, electionEventId, null);

		} catch (final PropertyReferenceException pre) {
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

		final ContestPage emptyContestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");

		ContestPage contestPage = null;

		final Sort sorting = SortingUtils.buildSorting(orderFieldNames, orderDirections);

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sorting);

		Page<Contest> page = null;

		try {
			if (excludedContestIds == null || excludedContestIds.isEmpty()) {

				final Optional<ElectionEvent> electionEvent = electionEventRepository.findById(electionEventId);
				if (electionEvent.isPresent()) {
					page = contestRepository.findByElectionEvent(electionEvent.get(), pageRequest);
				}
			} else {
				page = contestRepository.findNotBoundToBallotContests(electionEventId, excludedContestIds, pageRequest);
			}

			LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + electionEventId + " Got not bound to a specific ballot contests for election event.");
			contestPage = buildContestPage(page, electionEventId, null);

		} catch (final PropertyReferenceException pre) {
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

		final Optional<Ballot> ballotOpt = ballotRepository.findById(ballotId);

		if (!ballotOpt.isPresent()) {
			throw new ContestsBallotsBindingException("Ballot id not found");
		}

		final Ballot ballot = ballotOpt.get();

		if (ballot.getContestsBallots().isEmpty()) {
			return;
		}

		contestsBallotsRepository.deleteAll(ballot.getContestsBallots());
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

		final Set<ContestsBallots> boundContestsBallots = new HashSet<ContestsBallots>();

		final Optional<Ballot> ballot = ballotRepository.findById(ballotId);
		if (!ballot.isPresent()) {
			throw new ContestsBallotsBindingException("Ballot id not found");
		}

		for (int i = 0; i < contestIds.size(); i++) {

			final Optional<Contest> contest = contestRepository.findById(contestIds.get(i));

			if (!contest.isPresent()) {
				throw new ContestsBallotsBindingException("Contest id not found");
			}

			final ContestsBallots contestsBallots = new ContestsBallots();
			contestsBallots.getPrimaryKey().setBallot(ballot.get());
			contestsBallots.getPrimaryKey().setContest(contest.get());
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

		final Set<Ballot> databaseBoundBallots = getDatabaseBoundBallotsToContest(contest);
		final Set<Ballot> frontendBoundBallots = getFrontendBoundBallots(ballotIds);

		final Set<Ballot> toBeBoundBallots = new HashSet<>(frontendBoundBallots);
		toBeBoundBallots.removeAll(databaseBoundBallots);

		final Set<ContestsBallots> newContestsBallots = new HashSet<>();

		for (final Ballot ballot : toBeBoundBallots) {

			final ContestsBallots contestsBallots = new ContestsBallots();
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

		final Set<ContestsBallots> cbSetOfContest = contest.getContestsBallots();

		final Set<Ballot> databaseBoundBallots = getDatabaseBoundBallotsToContest(contest);
		final Set<Ballot> frontendBoundBallots = getFrontendBoundBallots(ballotIds);

		databaseBoundBallots.removeAll(frontendBoundBallots);

		for (final Ballot ballot : databaseBoundBallots) {

			final Set<ContestsBallots> cbSetOfBallot = ballot.getContestsBallots();

			final Map<Contest, Integer> contestOrderMap = new HashMap<>();

			int contestOrder = 0;
			ContestsBallots cbToBeRemoved = null;

			for (final ContestsBallots cb : cbSetOfBallot) {

				final Contest thisContest = cb.getPrimaryKey().getContest();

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
			for (final Map.Entry<Contest, Integer> entry : contestOrderMap.entrySet()) {
				final int order = entry.getValue();

				if (order > contestOrder) {
					entry.setValue(order - 1);
				}
			}

			for (final ContestsBallots cb : cbSetOfBallot) {
				final Contest thisContest = cb.getPrimaryKey().getContest();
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

		final Set<Ballot> databaseBoundBallots = new HashSet<>();
		final Set<ContestsBallots> cbSet = contest.getContestsBallots();

		for (final ContestsBallots cb : cbSet) {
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

		final Set<Ballot> frontendBoundBallots = new HashSet<>();

		if (frontendBoundBallotIds != null) {

			for (final String ballotId : frontendBoundBallotIds) {

				final Optional<Ballot> ballot = ballotRepository.findById(ballotId);

				if (!ballot.isPresent()) {
					continue;
				}

				frontendBoundBallots.add(ballot.get());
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

		final Set<ContestsBallots> contestsBallots = ballot.getContestsBallots();

		final Set<Contest> contests = new HashSet<>();

		for (final ContestsBallots cb : contestsBallots) {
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

		final BallotPage ballotPage;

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

		final ContestPage contestPage;

		if (page == null) {
			contestPage = new ContestPage(0, 0, 0L, 0, 0, new ArrayList<Contest>(), "N/A", "N/A");
		} else {
			contestPage = new ContestPage(page.getSize(), page.getTotalPages(), page.getTotalElements(), page.getNumber(), page.getNumberOfElements(),
					page.getContent(), electionEventId, electionEventTitle);
		}

		return contestPage;
	}
}
