/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Interface ContestRemoveService.
 */
public interface ContestRemoveService {

	/**
	 * Gets a list of contests to delete
	 *
	 * @param electionEventId     the election event id
	 * @param contestsIdsToDelete the contests ids to delete
	 * @return the list of contests
	 */
	List<Contest> getContestsToDelete(String electionEventId, List<String> contestsIdsToDelete);

	/**
	 * Delete contests.
	 *
	 * @param contest the contests to delete
	 */
	void deleteContest(final Contest contest);

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId the election event id
	 * @param contestIds      the contest ids
	 * @return the checks for bindings data
	 */
	HasBindingsData hasBindings(final String electionEventId, final List<String> contestIds);

	void reorderContestsBallots(Set<Ballot> affectedBallots);

	/**
	 * Update election event counters
	 *
	 * @param electionEventId the election event id
	 * @param deletedContest  the deleted contest
	 */
	void updateCounters(String electionEventId, Contest deletedContest);
}
