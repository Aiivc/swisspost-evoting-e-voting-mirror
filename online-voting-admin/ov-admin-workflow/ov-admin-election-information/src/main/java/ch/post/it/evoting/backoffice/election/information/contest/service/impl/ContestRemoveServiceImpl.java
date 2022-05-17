/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.impl;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toSet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestRemoveService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionRepresentation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionRepresentationRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.QuestionRepository;

/**
 * The Class ContestRemoveServiceImpl.
 */
@Service
public class ContestRemoveServiceImpl implements ContestRemoveService {

	/**
	 * The contest repository.
	 */
	@Autowired
	private ContestRepository contestRepository;

	/**
	 * The election event counters repository.
	 */
	@Autowired
	private ElectionEventCountersRepository electionEventCountersRepository;

	/**
	 * The election event counters service.
	 */
	@Autowired
	private ElectionEventCountersService electionEventCountersService;

	/**
	 * The bindings resolver service.
	 */
	@Autowired
	private BindingsResolverService bindingsResolverService;

	/**
	 * The question repository.
	 */
	@Autowired
	private QuestionRepository questionRepository;

	/**
	 * The election event representations repository.
	 */
	@Autowired
	private ElectionRepresentationRepository electionRepresentationRepository;

	/**
	 * Gets contests to delete
	 *
	 * @param electionEventId     the election event id
	 * @param contestsIdsToDelete the contests to delete
	 * @return the list of contests to be removed
	 */
	@Override
	@Transactional
	public List<Contest> getContestsToDelete(final String electionEventId, final List<String> contestsIdsToDelete) {

		final List<Contest> contestsToDelete = new ArrayList<>();

		if (contestsIdsToDelete == null) {
			return emptyList();
		}

		for (final String contestId : contestsIdsToDelete) {

			if (contestId == null) {
				continue;
			}

			final Optional<Contest> contestToDelete = contestRepository.findById(contestId);

			if (!contestToDelete.isPresent()) {
				LogUtil.error("OBJECT_ID=" + contestId + " Contest for election event with id " + electionEventId + " not found");
			} else {
				contestsToDelete.add(contestToDelete.get());
			}
		}

		return contestsToDelete;
	}

	/**
	 * Delete contest.
	 *
	 * @param contestToDelete the contest to delete
	 */
	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void deleteContest(final Contest contestToDelete) {

		LogUtil.debug(ActionOnResource.DELETE, "OBJECT_ID=" + contestToDelete.getId() + " Deleting contest.");

		deleteElectionRepresentations(contestToDelete);

		deleteQuestions(contestToDelete);

		contestRepository.deleteById(contestToDelete.getId());

		LogUtil.info(ActionOnResource.DELETE, "OBJECT_ID=" + contestToDelete.getId() + " Contest deleted.");

	}

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void reorderContestsBallots(final Set<Ballot> affectedBallots) {

		final Comparator<ContestsBallots> comparator = Comparator.comparingInt(ContestsBallots::getContestOrder);

		for (final Ballot affectedBallot : affectedBallots) {

			final List<ContestsBallots> contestsBallotsList = new ArrayList<>(affectedBallot.getContestsBallots());
			contestsBallotsList.sort(comparator);

			for (int i = 0; i < contestsBallotsList.size(); i++) {
				contestsBallotsList.get(i).setContestOrder(i);
			}
		}
	}

	@Transactional
	public void updateCounters(final String electionEventId, final Contest deletedContest) {

		final ElectionEventCounters electionEventCounters = electionEventCountersRepository.findByElectionEventId(electionEventId);
		// TODO: the next method should be refactored
		electionEventCountersService.updateCount(electionEventCounters, deletedContest);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId the election event id
	 * @param contestIds      the contest ids
	 * @return the checks for bindings data
	 */
	@Override
	public HasBindingsData hasBindings(final String electionEventId, final List<String> contestIds) {

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.setHasBindings(false);

		for (final String contestId : contestIds) {

			if (contestId == null) {
				continue;
			}

			final Optional<Contest> contest = contestRepository.findById(contestId);

			if (!contest.isPresent()) {
				LogUtil.error("OBJECT_ID=" + contestId + " Contest for election event with id " + electionEventId + " not found");
			} else if (contest.get().getElectionEvent().getId().equals(electionEventId)) {

				if (bindingsResolverService.hasTheContestBindings(contestId)) {
					LogUtil.info(ActionOnResource.READ, "OBJECT_ID=" + contestId + " Contest has bindings.");
					hasBindingsData.setHasBindings(true);
				}
			} else {
				hasBindingsData.getErrors().add(ResponseError.createError("Contest", "id", contestId, "system.invalid.election.event.id.for.contest",
						"Contest is from different election event."));
			}
		}

		return hasBindingsData;
	}

	/**
	 * Delete election representations associated to this contest options
	 *
	 * @param contest the contest to extract the options from
	 */
	private void deleteElectionRepresentations(final Contest contest) {

		final Set<Question> linkedQuestions = contest.getQuestions();

		final Set<Option> options = linkedQuestions.stream().map(Question::getOptions).flatMap(Collection::stream).collect(toSet());

		final List<ElectionRepresentation> electionRepresentations = electionRepresentationRepository.findByOptionIn(options);

		electionRepresentationRepository.deleteAllInBatch(electionRepresentations);
	}

	/**
	 * Delete orphan entities
	 *
	 * @param contestToDelete the contest to delete
	 */
	private void deleteQuestions(final Contest contestToDelete) {
		questionRepository.deleteAllInBatch(contestToDelete.getQuestions());
	}

}
